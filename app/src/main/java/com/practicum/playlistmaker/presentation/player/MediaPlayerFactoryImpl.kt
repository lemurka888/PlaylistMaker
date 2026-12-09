package com.practicum.playlistmaker.presentation.player

import android.media.MediaPlayer
import com.practicum.playlistmaker.presentation.player.MediaPlayerFactory

class MediaPlayerFactoryImpl : MediaPlayerFactory {
    override fun create(): MediaPlayer = MediaPlayer()
}