package com.practicum.playlistmaker.presentation.player

import android.media.MediaPlayer

interface MediaPlayerFactory {
    fun create(): MediaPlayer
}