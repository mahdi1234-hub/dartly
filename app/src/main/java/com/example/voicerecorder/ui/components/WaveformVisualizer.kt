package com.example.voicerecorder.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.voicerecorder.service.RecorderService

@Composable
fun WaveformVisualizer(modifier: Modifier = Modifier) {
    val amplitude by RecorderService.amplitudeFlow.collectAsState()
    val amplitudes = remember { mutableStateListOf<Float>() }

    if (amplitudes.size > 100) {
        amplitudes.removeAt(0)
    }
    amplitudes.add(amplitude)

    Canvas(modifier = modifier
        .fillMaxWidth()
        .height(200.dp)) {
        val width = size.width
        val height = size.height
        val centerY = height / 2
        val step = width / 100

        for (i in 0 until amplitudes.size) {
            val x = i * step
            val amp = amplitudes[i] * height
            drawLine(
                color = Color.White,
                start = Offset(x, centerY - amp / 2),
                end = Offset(x, centerY + amp / 2),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}
