package com.example.stopwatch.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stopwatch.R
import com.example.stopwatch.model.StopwatchStatus

@Composable
fun ControlButtons(
    status: StopwatchStatus,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        when (status) {
            StopwatchStatus.IDLE -> {
                PrimaryActionButton(
                    text = stringResource(R.string.start),
                    onClick = onStart
                )
            }

            StopwatchStatus.RUNNING -> {
                SecondaryActionButton(
                    text = stringResource(R.string.lap),
                    onClick = onLap
                )
                Spacer(modifier = Modifier.width(16.dp))
                PrimaryActionButton(
                    text = stringResource(R.string.pause),
                    onClick = onPause
                )
            }

            StopwatchStatus.PAUSED -> {
                SecondaryActionButton(
                    text = stringResource(R.string.reset),
                    onClick = onReset
                )
                Spacer(modifier = Modifier.width(16.dp))
                PrimaryActionButton(
                    text = stringResource(R.string.resume),
                    onClick = onResume
                )
            }
        }
    }
}

@Composable
private fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(text = text)
    }
}

@Composable
private fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(text = text)
    }
}
