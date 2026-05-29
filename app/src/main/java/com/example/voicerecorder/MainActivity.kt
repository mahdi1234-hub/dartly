package com.example.voicerecorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.voicerecorder.data.AppDatabase
import com.example.voicerecorder.data.Recording
import com.example.voicerecorder.ui.screens.HomeScreen
import com.example.voicerecorder.ui.screens.PlaybackScreen
import com.example.voicerecorder.ui.screens.RecordingScreen
import com.example.voicerecorder.ui.theme.VoiceRecorderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VoiceRecorderTheme {
                val db = remember { AppDatabase.getDatabase(applicationContext) }
                val recordings by db.recordingDao().getAllRecordings().collectAsState(initial = emptyList())
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
                var selectedRecording by remember { mutableStateOf<Recording?>(null) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BackgroundWrapper {
                        Scaffold(
                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            bottomBar = {
                                if (currentScreen != Screen.Recording) {
                                    NavigationBar(
                                        containerColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f),
                                        contentColor = androidx.compose.ui.graphics.Color.White
                                    ) {
                                        NavigationBarItem(
                                            selected = currentScreen == Screen.Home,
                                            onClick = { currentScreen = Screen.Home },
                                            icon = { Icon(Icons.Default.List, contentDescription = "Home") },
                                            label = { Text("Home") }
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == Screen.Recording,
                                            onClick = { currentScreen = Screen.Recording },
                                            icon = { Icon(Icons.Default.Add, contentDescription = "Record") },
                                            label = { Text("Record") }
                                        )
                                    }
                                }
                            }
                        ) { padding ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                when (currentScreen) {
                                    Screen.Home -> HomeScreen(
                                        recordings = recordings,
                                        onRecordingClick = {
                                            selectedRecording = it
                                            currentScreen = Screen.Playback
                                        }
                                    )
                                    Screen.Recording -> RecordingScreen(transcript = "")
                                    Screen.Playback -> selectedRecording?.let {
                                        PlaybackScreen(recording = it)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Recording : Screen()
    object Playback : Screen()
}

@Composable
fun BackgroundWrapper(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = "https://hoirqrkdgbmvpwutwuwj.supabase.co/storage/v1/object/public/assets/assets/46011e44-1f9d-4c5e-b716-300b8ce1381e_3840w.jpg",
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
