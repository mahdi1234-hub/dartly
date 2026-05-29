package com.example.voicerecorder.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LiveTranscriptView(transcript: String, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()

    LaunchedEffect(transcript) {
        if (transcript.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        item {
            Text(
                text = transcript,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 18.sp,
                lineHeight = 24.sp
            )
        }
    }
}
