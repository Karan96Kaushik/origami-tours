import { createHash } from 'node:crypto'
import { createRequire } from 'node:module'
import { mkdir, readFile, readdir, stat, writeFile } from 'node:fs/promises'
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

const modelDirectory = join(root, 'app', 'src', 'main', 'java', 'com', 'example', 'stopwatch', 'model')

function matchingParen(source, openIndex) {
  let depth = 0
  let inString = false
  let escaped = false
  for (let index = openIndex; index < source.length; index += 1) {
    const character = source[index]
    if (inString) {
      if (escaped) escaped = false
      else if (character === '\\') escaped = true
      else if (character === '"') inString = false
      continue
    }
    if (character === '"') inString = true
    else if (character === '(') depth += 1
    else if (character === ')' && --depth === 0) return index
  }
  throw new Error('Unclosed TourDefinition/TourStop call in Kotlin source')
}

function namedArguments(source) {
  const parts = []
  let start = 0
  let depth = 0
  let inString = false
  let escaped = false
  for (let index = 0; index < source.length; index += 1) {
    const character = source[index]
    if (inString) {
      if (escaped) escaped = false
      else if (character === '\\') escaped = true
      else if (character === '"') inString = false
      continue
    }
    if (character === '"') inString = true
    else if ('([{'.includes(character)) depth += 1
    else if (')]}'.includes(character)) depth -= 1
    else if (character === ',' && depth === 0) {
      parts.push(source.slice(start, index))
      start = index + 1
    }
  }
  parts.push(source.slice(start))

  const positional = []
  const named = parts.map((part) => {
    let equals = -1
    let partDepth = 0
    let partInString = false
    let partEscaped = false
    for (let index = 0; index < part.length; index += 1) {
      const character = part[index]
      if (partInString) {
        if (partEscaped) partEscaped = false
        else if (character === '\\') partEscaped = true
        else if (character === '"') partInString = false
        continue
      }
      if (character === '"') partInString = true
      else if ('([{'.includes(character)) partDepth += 1
      else if (')]}'.includes(character)) partDepth -= 1
      else if (character === '=' && partDepth === 0) {
        equals = index
        break
      }
    }
    if (equals < 0) {
      positional.push(part.trim())
      return null
    }
    return [part.slice(0, equals).trim(), part.slice(equals + 1).trim()]
  }).filter(Boolean)
  return { ...Object.fromEntries(named), $positional: positional }
}

function kotlinString(expression, fieldName) {
  if (typeof expression !== 'string') {
    throw new Error(`Missing string literal for ${fieldName}`)
  }
  const value = expression.trim()
  if (!value.startsWith('"') || !value.endsWith('"')) {
    throw new Error(`Expected a string literal for ${fieldName}: ${value}`)
  }
  return JSON.parse(value)
}

function parseCalls(source, callName) {
  const calls = []
  const token = new RegExp(`(?<!class )\\b${callName}\\s*\\(`, 'g')
  for (const match of source.matchAll(token)) {
    const openIndex = source.indexOf('(', match.index)
    const closeIndex = matchingParen(source, openIndex)
    calls.push(namedArguments(source.slice(openIndex + 1, closeIndex)))
    token.lastIndex = closeIndex + 1
  }
  return calls
}

function parseDefinitions(source) {
  const definitions = []
  const token = /\bval\s+\w+\s*=\s*(TourDefinition|themedTour)\s*\(/g
  for (const match of source.matchAll(token)) {
    const callName = match[1]
    const openIndex = source.indexOf('(', match.index)
    const closeIndex = matchingParen(source, openIndex)
    definitions.push({ callName, args: namedArguments(source.slice(openIndex + 1, closeIndex)) })
    token.lastIndex = closeIndex + 1
  }
  return definitions
}

function stopFromArguments(stopArgs, context) {
  const [positionalId, positionalName, positionalDetail, positionalStory] = stopArgs.$positional
  if (!(stopArgs.id ?? positionalId)) {
    throw new Error(`Could not parse stop arguments for ${context}: ${JSON.stringify(stopArgs)}`)
  }
  return {
    id: kotlinString(stopArgs.id ?? positionalId, `${context} stop id`),
    name: kotlinString(stopArgs.name ?? positionalName, `${context} stop name`),
    detail: kotlinString(stopArgs.detail ?? positionalDetail, `${context} stop detail`),
    story: kotlinString(stopArgs.story ?? positionalStory, `${context} stop story`),
  }
}

async function loadTourClips() {
  const files = (await readdir(modelDirectory)).filter((file) => file.endsWith('.kt'))
  const placeLibraryPath = join(modelDirectory, 'EdinburghPlaceLibrary.kt')
  const placeLibrarySource = await readFile(placeLibraryPath, 'utf8')
  const placeLibrary = new Map()
  const placeToken = /\bval\s+(\w+)\s*=\s*TourStop\s*\(/g
  for (const match of placeLibrarySource.matchAll(placeToken)) {
    const openIndex = placeLibrarySource.indexOf('(', match.index)
    const closeIndex = matchingParen(placeLibrarySource, openIndex)
    const args = namedArguments(placeLibrarySource.slice(openIndex + 1, closeIndex))
    placeLibrary.set(match[1], stopFromArguments(args, `shared place ${match[1]}`))
    placeToken.lastIndex = closeIndex + 1
  }

  const clips = []
  for (const file of files) {
    const source = await readFile(join(modelDirectory, file), 'utf8')
    for (const { callName, args: tourArgs } of parseDefinitions(source)) {
      const tourId = kotlinString(tourArgs.id, 'tour id')
      if (tourId === 'ripper-walk') continue
      const slug = tourId.replace(/[^a-z0-9]+/g, '_').replace(/^_|_$/g, '')
      const title = kotlinString(tourArgs.title, `${tourId} title`)
      const introduction = kotlinString(tourArgs.introduction, `${tourId} introduction`)
      const duration = kotlinString(tourArgs.durationLabel ?? tourArgs.duration, `${tourId} duration`)
      const advice = kotlinString(tourArgs.walkingAdvice ?? tourArgs.advice, `${tourId} advice`)
      const summary = kotlinString(tourArgs.routeSummary ?? tourArgs.summary, `${tourId} summary`)
      const notes = kotlinString(tourArgs.sourceNotes ?? tourArgs.notes, `${tourId} notes`)
      const warningExpression = tourArgs.contentWarning ?? tourArgs.warning
      const contentWarning = warningExpression
        ? `Content note: ${kotlinString(warningExpression, `${tourId} content warning`)}`
        : ''
      clips.push({
        id: `tour_${slug}_overview`,
        tourId,
        stopId: null,
        text: `${title}. ${introduction} Allow ${duration}. ${advice}. ${summary} ${notes} ${contentWarning}`.trim(),
      })

      const stopsExpression = tourArgs.stops.trim()
      const stopsMatch = callName === 'TourDefinition'
        ? stopsExpression.match(/^listOf\s*\(/)
        : null
      let stopsSource = stopsExpression
      if (stopsMatch) {
        const stopsOpenIndex = stopsExpression.indexOf('(', stopsMatch.index)
        const stopsCloseIndex = matchingParen(stopsExpression, stopsOpenIndex)
        stopsSource = stopsExpression.slice(stopsOpenIndex + 1, stopsCloseIndex)
      }

      const stops = parseCalls(stopsSource, 'TourStop').map((args) => stopFromArguments(args, tourId))
      for (const args of parseCalls(stopsSource, 'routeStop')) {
        const [placeExpression, stopIdExpression] = args.$positional
        if (typeof stopIdExpression !== 'string') {
          throw new Error(`Invalid routeStop arguments in ${tourId}: ${JSON.stringify(args.$positional)}`)
        }
        const placeName = placeExpression?.match(/EdinburghPlaces\.(\w+)/)?.[1]
        const place = placeLibrary.get(placeName)
        if (!place) throw new Error(`Unknown shared place ${placeExpression} in ${tourId}`)
        const copyMatch = placeExpression.match(/\.copy\s*\((.*)\)$/s)
        const overrides = copyMatch ? namedArguments(copyMatch[1]) : {}
        const resolvedPlace = { ...place }
        for (const field of ['name', 'detail', 'story']) {
          if (overrides[field]) resolvedPlace[field] = kotlinString(overrides[field], `${tourId} ${placeName} ${field}`)
        }
        stops.push({ ...resolvedPlace, id: kotlinString(stopIdExpression, `${tourId} stop id`) })
      }
      const copiedPlacePattern = /EdinburghPlaces\.(\w+)\.copy\s*\(/g
      for (const match of stopsSource.matchAll(copiedPlacePattern)) {
        const openIndex = stopsSource.indexOf('(', match.index)
        const closeIndex = matchingParen(stopsSource, openIndex)
        const args = namedArguments(stopsSource.slice(openIndex + 1, closeIndex))
        const place = placeLibrary.get(match[1])
        if (!place) throw new Error(`Unknown shared place EdinburghPlaces.${match[1]} in ${tourId}`)
        stops.push({ ...place, id: kotlinString(args.id, `${tourId} stop id`) })
        copiedPlacePattern.lastIndex = closeIndex + 1
      }
      if (stops.length === 0) throw new Error(`No stops found for ${tourId}`)

      for (const stop of stops) {
        const { id: stopId, name, detail, story } = stop
        clips.push({
          id: `tour_${slug}_stop_${stopId}`,
          tourId,
          stopId,
          text: `${name}. ${detail}. ${story}`,
        })
      }
    }
  }
  return clips
}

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
  const clips = await loadTourClips()
  if (clips.length === 0) throw new Error('No non-Ripper tour narration clips found')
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
    clips: { ...existing.clips },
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