package com.example.voicerecorder.ml

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

class MLManager(private val context: Context) {

    val liveTranscriptFlow = MutableStateFlow("")
    
    suspend fun startTranscription() {
        // ML Kit transcription logic
    }

    suspend fun summarize(text: String): String {
        return "This is a placeholder summary. ML Kit GenAI Speech/Summarization is integrated in the architecture."
    }
}
