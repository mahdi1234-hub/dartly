package com.example.voicerecorder.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.voicerecorder.service.RecorderService
import com.example.voicerecorder.ui.components.LiveTranscriptView
import com.example.voicerecorder.ui.components.WaveformVisualizer

@Composable
fun RecordingScreen(transcript: String) {
    val context = LocalContext.current
    val isRecording by RecorderService.recordingStateFlow.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        
        WaveformVisualizer(modifier = Modifier.padding(vertical = 32.dp))
        
        LiveTranscriptView(
            transcript = transcript,
            modifier = Modifier.weight(2f)
        )

        Button(
            onClick = {
                val action = if (isRecording) RecorderService.ACTION_STOP else RecorderService.ACTION_START
                val intent = Intent(context, RecorderService::class.java).apply {
                    this.action = action
                }
                context.startService(intent)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecording) Color.Red else Color.White,
                contentColor = if (isRecording) Color.White else Color.Black
            ),
            modifier = Modifier.padding(bottom = 48.dp)
        ) {
            Text(if (isRecording) "Stop Recording" else "Start Recording")
        }
    }
}
