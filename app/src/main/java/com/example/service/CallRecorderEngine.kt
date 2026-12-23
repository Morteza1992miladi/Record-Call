package com.example.service

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import com.example.data.model.AudioFormatPreset
import com.example.data.model.AudioSourceOption
import java.io.File

data class StartedRecorderInfo(
    val outputFile: File,
    val usedAudioSource: AudioSourceOption,
    val usedPreset: AudioFormatPreset,
    val startedAtMillis: Long,
    val fallbackApplied: Boolean
)

class CallRecorderEngine(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startedAtMillis: Long = 0L

    val isRecording: Boolean
        get() = recorder != null

    fun startRecording(
        outputFile: File,
        preset: AudioFormatPreset,
        preferredSource: AudioSourceOption,
        isManualMemo: Boolean = false
    ): Result<StartedRecorderInfo> {
        stopAndReleaseInternal()

        val sourceChain = if (isManualMemo) {
            listOf(AudioSourceOption.VOICE_RECOGNITION, AudioSourceOption.MIC)
        } else {
            buildSourceChain(preferredSource)
        }

        var lastError: Throwable? = null
        for ((index, sourceOption) in sourceChain.withIndex()) {
            val attempt = runCatching {
                val instance = createMediaRecorder().apply {
                    setAudioSource(mapAudioSource(sourceOption))
                    if (preset == AudioFormatPreset.ULTRA_COMPACT_AMR) {
                        setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                        setAudioEncoder(MediaRecorder.AudioEncoder.AMR_WB)
                        setAudioSamplingRate(16000)
                        setAudioEncodingBitRate(23850)
                    } else {
                        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                        setAudioChannels(1)
                        setAudioSamplingRate(preset.sampleRateHz)
                        setAudioEncodingBitRate(preset.bitrateKbps * 1000)
                    }
                    setOutputFile(outputFile.absolutePath)
                    prepare()
                    start()
                }
                recorder = instance
                currentFile = outputFile
                startedAtMillis = System.currentTimeMillis()
                StartedRecorderInfo(
                    outputFile = outputFile,
                    usedAudioSource = sourceOption,
                    usedPreset = preset,
                    startedAtMillis = startedAtMillis,
                    fallbackApplied = index > 0
                )
            }
            if (attempt.isSuccess) return attempt
            lastError = attempt.exceptionOrNull()
            runCatching { recorder?.release() }
            recorder = null
            runCatching { if (outputFile.exists()) outputFile.delete() }
        }

        return Result.failure(lastError ?: IllegalStateException("خطا در شروع ضبط صدا"))
    }

    fun getMaxAmplitude(): Int {
        return runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
    }

    fun stopRecording(): Pair<File?, Long> {
        val file = currentFile
        val start = startedAtMillis
        val elapsed = if (start > 0L) (System.currentTimeMillis() - start).coerceAtLeast(0L) else 0L
        stopAndReleaseInternal()
        return file to elapsed
    }

    fun cancelRecording() {
        val file = currentFile
        stopAndReleaseInternal()
        runCatching { file?.delete() }
    }

    private fun stopAndReleaseInternal() {
        val instance = recorder
        recorder = null
        currentFile = null
        startedAtMillis = 0L
        if (instance != null) {
            runCatching { instance.stop() }
            runCatching { instance.reset() }
            runCatching { instance.release() }
        }
    }

    private fun createMediaRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
    }

    private fun buildSourceChain(preferred: AudioSourceOption): List<AudioSourceOption> {
        return listOf(
            preferred,
            AudioSourceOption.VOICE_RECOGNITION,
            AudioSourceOption.CAMCORDER,
            AudioSourceOption.VOICE_COMMUNICATION,
            AudioSourceOption.MIC
        ).distinct()
    }

    private fun mapAudioSource(option: AudioSourceOption): Int {
        return when (option) {
            AudioSourceOption.VOICE_CALL -> MediaRecorder.AudioSource.VOICE_CALL
            AudioSourceOption.VOICE_RECOGNITION -> MediaRecorder.AudioSource.VOICE_RECOGNITION
            AudioSourceOption.CAMCORDER -> MediaRecorder.AudioSource.CAMCORDER
            AudioSourceOption.VOICE_COMMUNICATION -> MediaRecorder.AudioSource.VOICE_COMMUNICATION
            AudioSourceOption.MIC -> MediaRecorder.AudioSource.MIC
        }
    }
}
