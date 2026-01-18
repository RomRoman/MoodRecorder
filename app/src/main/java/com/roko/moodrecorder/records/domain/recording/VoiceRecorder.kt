package com.roko.moodrecorder.records.domain.recording

import kotlinx.coroutines.flow.StateFlow

interface VoiceRecorder {
    val recordingDetails: StateFlow<RecordingDetails>
    fun start()
    fun pause()
    fun resume()
    fun stop()
    fun cancel()
}