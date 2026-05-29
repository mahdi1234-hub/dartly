package com.example.voicerecorder.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.voicerecorder.data.Recording
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(recordings: List<Recording>, onRecordingClick: (Recording) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Recordings",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(16.dp)
        )
        
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(recordings) { recording ->
                RecordingItem(recording = recording, onClick = { onRecordingClick(recording) })
            }
        }
    }
}

@Composable
fun RecordingItem(recording: Recording, onClick: () -> Unit) {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = recording.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = sdf.format(Date(recording.timestamp)), color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                Text(text = formatDuration(recording.duration), color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
            }
        }
    }
}

fun formatDuration(durationMs: Long): String {
    val seconds = (durationMs / 1000) % 60
    val minutes = (durationMs / (1000 * 60)) % 60
    return String.format("%02d:%02d", minutes, seconds)
}
