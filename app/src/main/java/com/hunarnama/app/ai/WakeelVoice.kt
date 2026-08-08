package com.hunarnama.app.ai

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.File
import java.util.Locale

private const val TAG = "WakeelVoice"

/**
 * Handles all voice I/O for Hunar Nama.
 *
 * INPUT:  MediaRecorder captures Urdu speech → file → sent to Gemini multimodal
 * OUTPUT: Android TextToSpeech speaks Wakeel's decisions in Urdu
 *
 * No external STT service needed — Gemini handles transcription.
 * No external TTS service needed — Android TTS handles Urdu output.
 */
class WakeelVoice(private val context: Context) {

    // ── Text to Speech ────────────────────────────────────────────────────────

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val urduLocale = Locale("ur", "PK")
                val result = tts?.setLanguage(urduLocale)

                ttsReady = when (result) {
                    TextToSpeech.LANG_MISSING_DATA,
                    TextToSpeech.LANG_NOT_SUPPORTED -> {
                        // Fallback to Hindi — closest available on most devices
                        Log.w(TAG, "Urdu TTS not available, falling back to Hindi")
                        tts?.setLanguage(Locale("hi", "IN"))
                        true
                    }
                    else -> {
                        Log.d(TAG, "Urdu TTS ready")
                        true
                    }
                }

                tts?.setSpeechRate(0.85f)   // Slightly slower — clearer for all ages
                tts?.setPitch(1.0f)
            }
        }
    }

    /**
     * Speak the Wakeel's decision aloud in Urdu.
     * Called automatically after every agent action.
     */
    fun speak(urduText: String) {
        if (!ttsReady) {
            Log.w(TAG, "TTS not ready yet, skipping speech")
            return
        }
        tts?.speak(
            urduText,
            TextToSpeech.QUEUE_FLUSH,   // Interrupt any current speech
            null,
            "wakeel_${System.currentTimeMillis()}"
        )
        Log.d(TAG, "Speaking: $urduText")
    }

    fun stopSpeaking() {
        tts?.stop()
    }

    fun isSpeaking(): Boolean = tts?.isSpeaking == true

    // ── Microphone recording ──────────────────────────────────────────────────

    private var mediaRecorder: MediaRecorder? = null
    private var currentRecordingFile: File? = null
    var isRecording = false
        private set

    /**
     * Start recording — call when mic button is pressed.
     * Returns the output file path for reference.
     */
    fun startRecording(): File? {
        // Check RECORD_AUDIO at the moment we're about to record, not just at request time —
        // a user can grant-then-revoke the permission in system settings between the two.
        val permissionGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        Log.d(TAG, "RECORD_AUDIO permission granted: $permissionGranted")

        if (!permissionGranted) {
            Log.e(TAG, "Cannot start recording — RECORD_AUDIO permission not granted")
            return null
        }

        return try {
            val outputFile = File(context.cacheDir, "voice_${System.currentTimeMillis()}.mp4")
            currentRecordingFile = outputFile
            Log.d(TAG, "Recording output file: ${outputFile.absolutePath}")

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            mediaRecorder?.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(128000)
                setOutputFile(outputFile.absolutePath)

                prepare()
                Log.d(TAG, "MediaRecorder.prepare() succeeded")

                start()
                Log.d(TAG, "MediaRecorder.start() succeeded")
            }

            isRecording = true
            Log.d(TAG, "Recording started: ${outputFile.absolutePath}")
            outputFile

        } catch (e: Exception) {
            // If prepare()/start() throws (e.g. SecurityException from a missing permission,
            // or IllegalStateException from a bad source/format/encoder combo), this is where
            // it lands — not swallowed silently, always logged with the real exception.
            Log.e(TAG, "Failed to start recording (prepare/start threw)", e)
            mediaRecorder?.release()
            mediaRecorder = null
            isRecording = false
            null
        }
    }

    /**
     * Stop recording — call when mic button is released.
     * Returns the recorded file for sending to Gemini.
     */
    fun stopRecording(): File? {
        val recorder = mediaRecorder
        if (recorder == null) {
            Log.w(TAG, "stopRecording() called but no active MediaRecorder")
            return null
        }

        val stoppedCleanly = try {
            recorder.stop()
            Log.d(TAG, "MediaRecorder.stop() succeeded")
            true
        } catch (e: Exception) {
            // MediaRecorder.stop() throws RuntimeException when start() never actually
            // captured any valid audio (e.g. no data reached the encoder) — this is the
            // single most common signal of a MediaRecorder configuration/permission problem.
            Log.e(TAG, "MediaRecorder.stop() failed — no valid audio was captured", e)
            false
        }

        try {
            recorder.release()
        } catch (e: Exception) {
            Log.e(TAG, "MediaRecorder.release() threw", e)
        }

        mediaRecorder = null
        isRecording = false

        val file = currentRecordingFile
        val sizeBytes = file?.length() ?: -1L
        Log.d(TAG, "Recording stopped: ${file?.absolutePath}, size=$sizeBytes bytes, stoppedCleanly=$stoppedCleanly")

        if (sizeBytes <= 0) {
            Log.w(TAG, "Recorded file is 0 bytes — no audio was captured. Check RECORD_AUDIO permission and MediaRecorder config.")
        } else if (sizeBytes < 1000) {
            Log.w(TAG, "Recorded file is suspiciously small ($sizeBytes bytes) — likely captured little to no real audio.")
        }

        return if (stoppedCleanly && sizeBytes > 0) file else null
    }

    fun cleanup() {
        mediaRecorder?.release()
        mediaRecorder = null
        tts?.shutdown()
        tts = null
    }

    // ── Pre-recorded demo backup ──────────────────────────────────────────────

    /**
     * For demo day: if the mic fails or wifi is slow, play a pre-recorded
     * voice note instead of recording live. Place your backup audio files
     * in app/src/main/res/raw/ as rafiq_registration.mp4 and demand_demo.mp4
     *
     * To use: copy the raw resource to cache, return the File
     */
    fun getBackupVoiceFile(resourceName: String): File? {
        return try {
            val resId = context.resources.getIdentifier(
                resourceName, "raw", context.packageName
            )
            if (resId == 0) return null

            val outputFile = File(context.cacheDir, "$resourceName.mp4")
            context.resources.openRawResource(resId).use { input ->
                outputFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            outputFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load backup voice file", e)
            null
        }
    }
}
