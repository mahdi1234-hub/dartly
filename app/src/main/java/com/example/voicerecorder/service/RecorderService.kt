package com.example.voicerecorder.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.voicerecorder.data.AppDatabase
import com.example.voicerecorder.data.Recording
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile

class RecorderService : Service() {

    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private var recordingJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    private lateinit var currentFile: File
    private var startTime: Long = 0

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        val amplitudeFlow = MutableStateFlow(0f)
        val recordingStateFlow = MutableStateFlow(false)
        
        private const val CHANNEL_ID = "recorder_channel"
        private const val NOTIFICATION_ID = 1
        
        private const val SAMPLE_RATE = 44100
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startRecording()
            ACTION_STOP -> stopRecording()
        }
        return START_NOT_STICKY
    }

    private fun startRecording() {
        if (isRecording) return
        
        val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT,
            bufferSize
        )

        if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
            return
        }

        currentFile = File(getExternalFilesDir(null), "recording_${System.currentTimeMillis()}.wav")
        startTime = System.currentTimeMillis()
        
        audioRecord?.startRecording()
        isRecording = true
        recordingStateFlow.value = true

        startForeground(NOTIFICATION_ID, createNotification())

        recordingJob = serviceScope.launch {
            writeAudioDataToFile(currentFile, bufferSize)
        }
    }

    private fun writeAudioDataToFile(file: File, bufferSize: Int) {
        val data = ByteArray(bufferSize)
        val fos = FileOutputStream(file)
        
        writeWavHeader(fos, CHANNEL_CONFIG, SAMPLE_RATE, AUDIO_FORMAT, 0)

        var totalAudioLen: Long = 0
        try {
            while (isRecording) {
                val read = audioRecord?.read(data, 0, bufferSize) ?: 0
                if (read > 0) {
                    fos.write(data, 0, read)
                    totalAudioLen += read
                    
                    var maxAmplitude = 0
                    for (i in 0 until read step 2) {
                        val sample = ((data[i+1].toInt() shl 8) or (data[i].toInt() and 0xFF)).toShort()
                        if (Math.abs(sample.toInt()) > maxAmplitude) {
                            maxAmplitude = Math.abs(sample.toInt())
                        }
                    }
                    amplitudeFlow.value = maxAmplitude.toFloat() / 32768f
                }
            }
        } finally {
            fos.close()
            updateWavHeader(file)
        }
    }

    private fun stopRecording() {
        if (!isRecording) return
        isRecording = false
        recordingStateFlow.value = false
        
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        
        recordingJob?.cancel()
        
        val duration = System.currentTimeMillis() - startTime
        saveRecordingToDb(currentFile.absolutePath, duration)
        
        stopForeground(true)
        stopSelf()
    }

    private fun saveRecordingToDb(path: String, duration: Long) {
        serviceScope.launch {
            val db = AppDatabase.getDatabase(applicationContext)
            db.recordingDao().insertRecording(
                Recording(
                    title = "New Recording",
                    timestamp = startTime,
                    duration = duration,
                    filePath = path
                )
            )
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Voice Recorder",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Recording Audio")
            .setContentText("Tap to open app")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
    }

    private fun writeWavHeader(
        out: FileOutputStream,
        channelConfig: Int,
        sampleRate: Int,
        audioFormat: Int,
        dataLength: Long
    ) {
        val channels = if (channelConfig == AudioFormat.CHANNEL_IN_MONO) 1 else 2
        val bitDepth = if (audioFormat == AudioFormat.ENCODING_PCM_16BIT) 16 else 8
        val byteRate = sampleRate * channels * bitDepth / 8
        val totalDataLen = dataLength + 36
        
        val header = ByteArray(44)
        header[0] = 'R'.toByte()
        header[1] = 'I'.toByte()
        header[2] = 'F'.toByte()
        header[3] = 'F'.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.toByte()
        header[9] = 'A'.toByte()
        header[10] = 'V'.toByte()
        header[11] = 'E'.toByte()
        header[12] = 'f'.toByte()
        header[13] = 'm'.toByte()
        header[14] = 't'.toByte()
        header[15] = ' '.toByte()
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * bitDepth / 8).toByte()
        header[33] = 0
        header[34] = bitDepth.toByte()
        header[35] = 0
        header[36] = 'd'.toByte()
        header[37] = 'a'.toByte()
        header[38] = 't'.toByte()
        header[39] = 'a'.toByte()
        header[40] = (dataLength and 0xff).toByte()
        header[41] = ((dataLength shr 8) and 0xff).toByte()
        header[42] = ((dataLength shr 16) and 0xff).toByte()
        header[43] = ((dataLength shr 24) and 0xff).toByte()
        
        out.write(header, 0, 44)
    }

    private fun updateWavHeader(file: File) {
        val totalDataLen = file.length() - 44
        val totalFileLen = file.length() - 8
        val raf = RandomAccessFile(file, "rw")
        
        raf.seek(4)
        raf.write(byteArrayOf(
            (totalFileLen and 0xff).toByte(),
            ((totalFileLen shr 8) and 0xff).toByte(),
            ((totalFileLen shr 16) and 0xff).toByte(),
            ((totalFileLen shr 24) and 0xff).toByte()
        ))
        
        raf.seek(40)
        raf.write(byteArrayOf(
            (totalDataLen and 0xff).toByte(),
            ((totalDataLen shr 8) and 0xff).toByte(),
            ((totalDataLen shr 16) and 0xff).toByte(),
            ((totalDataLen shr 24) and 0xff).toByte()
        ))
        raf.close()
    }
}
