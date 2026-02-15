package com.roko.moodrecorder.records.domain.audio

import kotlinx.coroutines.flow.StateFlow

interface AudioPayer {
    val activeTrack: StateFlow<AudioTrack?>
    fun play(filePath: String, onComplete: () -> Unit)
    fun pause()
    fun resume()
    fun stop()
}