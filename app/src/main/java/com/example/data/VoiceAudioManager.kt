package com.example.data

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceAudioManager(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var player: MediaPlayer? = null

    fun startRecording(): File? {
        stopRecording(discard = true)
        return try {
            val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
            val file = File(dir, "vn_${System.currentTimeMillis()}.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = r
            outputFile = file
            file
        } catch (_: Exception) {
            outputFile = null
            recorder = null
            null
        }
    }

    fun stopRecording(discard: Boolean = false): File? {
        val file = outputFile
        try {
            recorder?.stop()
        } catch (_: Exception) {
            if (file != null && file.exists()) file.delete()
        } finally {
            try {
                recorder?.release()
            } catch (_: Exception) {
            }
            recorder = null
            outputFile = null
        }
        if (discard && file != null && file.exists()) {
            file.delete()
            return null
        }
        return if (file != null && file.exists() && file.length() > 0L) file else null
    }

    fun play(filePath: String, onCompleted: () -> Unit): Boolean {
        stopPlayback()
        val f = File(filePath)
        if (!f.exists()) return false
        return try {
            player = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    stopPlayback()
                    onCompleted()
                }
                start()
            }
            true
        } catch (_: Exception) {
            stopPlayback()
            false
        }
    }

    fun stopPlayback() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    fun release() {
        stopRecording(discard = true)
        stopPlayback()
    }
}
