package com.example.voicerecorder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class Recording(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val timestamp: Long,
    val duration: Long,
    val filePath: String,
    val transcript: String? = null,
    val summary: String? = null
)
