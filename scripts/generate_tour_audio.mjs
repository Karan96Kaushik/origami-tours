import { createHash } from 'node:crypto'
import { createRequire } from 'node:module'
import { mkdir, readFile, stat, writeFile } from 'node:fs/promises'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const nightingalePackage = fileURLToPath(new URL('../../nightingale/package.json', import.meta.url))
const require = createRequire(nightingalePackage)
const { DescribeVoicesCommand, PollyClient, SynthesizeSpeechCommand } = require('@aws-sdk/client-polly')
const { fromIni } = require('@aws-sdk/credential-provider-ini')

const root = join(dirname(fileURLToPath(import.meta.url)), '..')
const rawDirectory = join(root, 'app', 'src', 'main', 'res', 'raw')
const manifestDirectory = join(root, 'app', 'src', 'main', 'assets')
const manifestPath = join(manifestDirectory, 'tour_audio_manifest.json')
const region = process.env.POLLY_REGION || 'us-east-1'
const profile = process.env.AWS_PROFILE || 'mis-api-full'
const voiceId = 'Amy'
const languageCode = 'en-GB'
const engine = 'generative'

const clips = [
  {
    id: 'ripper_overview',
    text: 'The Ripper Walk. Whitechapel and Spitalfields. An East End route through eleven waypoints. Allow about three hours and walk in daylight. The mapped route begins at Spitalfields Market; the written guide uses Liverpool Street station as the start and return point. Check current access and street conditions before setting out.',
  },
  {
    id: 'ripper_stop_01',
    text: 'Spitalfields Market. Route start, market entrance. The mapped walk begins at Spitalfields Market and heads east toward Whitechapel. The written guide uses Liverpool Street station as the practical start and finish point.',
  },
  {
    id: 'ripper_stop_02',
    text: "Mary Jane Kelly. Whitechapel, nearby historical site. This waypoint marks the area associated with Mary Jane Kelly, the last of the five canonical victims. The original location was in Miller's Court, which no longer survives.",
  },
  {
    id: 'ripper_stop_03',
    text: "Goulston Street. The apron fragment site. A fragment of Catherine Eddowes's apron was found in a doorway here after the Mitre Square murder. The associated message and its handling remain part of the case's disputed history.",
  },
  {
    id: 'ripper_stop_04',
    text: 'Mitre Square. Catherine Eddowes waypoint. Catherine Eddowes was killed in Mitre Square on 30 September 1888. The square is one of the better-known surviving locations on the route.',
  },
  {
    id: 'ripper_stop_05',
    text: 'Hoop and Grapes. Aldgate High Street. This timber-framed pub dates to the seventeenth century and survived the Great Fire of London. It offers a change of focus from the case toward the older built fabric of the area.',
  },
  {
    id: 'ripper_stop_06',
    text: "Whitechapel Bell Foundry. Whitechapel Road. The bell foundry was established in 1570 and closed in 2017. Its history includes casting the Liberty Bell and Big Ben's Great Bell.",
  },
  {
    id: 'ripper_stop_07',
    text: 'Royal London Hospital. Whitechapel Road. The hospital has occupied this site since 1757. The route passes its main entrance before turning back through streets associated with the case.',
  },
  {
    id: 'ripper_stop_08',
    text: 'Mary Ann Nichols. Durward Street area. Mary Ann Nichols was found near Durward Street on 31 August 1888. The exact historic street layout has changed, so treat this as an area waypoint rather than a preserved scene.',
  },
  {
    id: 'ripper_stop_09',
    text: 'Annie Chapman. Hanbury Street. Annie Chapman was found in a yard behind 29 Hanbury Street on 8 September 1888. The original buildings and yard do not remain in their historic form.',
  },
  {
    id: 'ripper_stop_10',
    text: 'Fournier Street. Eighteenth-century streetscape. Fournier Street is known for its surviving eighteenth-century houses. Look for the architectural details that distinguish this stretch from the newer surrounding streets.',
  },
  {
    id: 'ripper_stop_11',
    text: 'Ten Bells. Route finish, Commercial Street. The Ten Bells has stood in the neighbourhood since the eighteenth century and is closely associated with the Ripper story. From here, continue toward Brushfield Street and Bishopsgate for Liverpool Street station.',
  },
]

const dryRun = process.argv.includes('--dry-run')
const force = process.argv.includes('--force')
const textHash = (text) => createHash('sha256')
  .update(`${engine}\n${voiceId}\n${languageCode}\n${text}`)
  .digest('hex')

async function exists(path) {
  try {
    return (await stat(path)).isFile()
  } catch (error) {
    if (error?.code === 'ENOENT') return false
    throw error
  }
}

async function synthesize(client, text) {
  for (let attempt = 0; attempt < 4; attempt += 1) {
    try {
      const response = await client.send(new SynthesizeSpeechCommand({
        Engine: engine,
        OutputFormat: 'mp3',
        SampleRate: '24000',
        TextType: 'text',
        Text: text,
        VoiceId: voiceId,
        LanguageCode: languageCode,
      }))
      if (!response.AudioStream || !('transformToByteArray' in response.AudioStream)) {
        throw new Error('Polly returned an empty audio stream')
      }
      return await response.AudioStream.transformToByteArray()
    } catch (error) {
      const throttled = error?.name === 'ThrottlingException' || error?.name === 'TooManyRequestsException'
      if (!throttled || attempt === 3) throw error
      await new Promise((resolve) => setTimeout(resolve, 500 * 2 ** attempt))
    }
  }
}

async function main() {
  for (const clip of clips) {
    if (!clip.text.trim() || clip.text.length > 3000) {
      throw new Error(`${clip.id} must contain 1 to 3000 characters`)
    }
  }

  let existing = { clips: {} }
  try {
    existing = JSON.parse(await readFile(manifestPath, 'utf8'))
  } catch (error) {
    if (error?.code !== 'ENOENT') throw error
  }

  const client = dryRun ? null : new PollyClient({
    region,
    credentials: fromIni({ profile }),
  })
  if (client) {
    const response = await client.send(new DescribeVoicesCommand({
      Engine: engine,
      LanguageCode: languageCode,
    }))
    if (!response.Voices?.some((voice) => voice.Id === voiceId)) {
      throw new Error(`${voiceId} ${languageCode} ${engine} voice is unavailable in ${region}`)
    }
  }

  const manifest = {
    engine,
    region,
    voiceId,
    languageCode,
    sampleRate: '24000',
    clips: {},
  }
  let generated = 0
  let skipped = 0

  for (const clip of clips) {
    const file = `${clip.id}.mp3`
    const path = join(rawDirectory, file)
    const hash = textHash(clip.text)
    const previous = existing.clips?.[clip.id]
    if (!force && previous?.textHash === hash && await exists(path)) {
      skipped += 1
      manifest.clips[clip.id] = { file, textHash: hash }
      console.log(`skip ${file}`)
      continue
    }
    if (dryRun) {
      generated += 1
      manifest.clips[clip.id] = { file, textHash: hash }
      console.log(`would synthesize ${file}`)
      continue
    }

    const audio = await synthesize(client, clip.text)
    await mkdir(rawDirectory, { recursive: true })
    await writeFile(path, audio)
    generated += 1
    manifest.clips[clip.id] = { file, textHash: hash }
    console.log(`wrote ${file} (${audio.byteLength} bytes)`)
  }

  if (!dryRun) {
    await mkdir(manifestDirectory, { recursive: true })
    await writeFile(manifestPath, `${JSON.stringify(manifest, null, 2)}\n`)
  }
  console.log(dryRun ? `dry run: ${generated} to synthesize, ${skipped} unchanged` : `generated ${generated}, skipped ${skipped}`)
}

main().catch((error) => {
  console.error(error instanceof Error ? error.message : error)
  process.exitCode = 1
})