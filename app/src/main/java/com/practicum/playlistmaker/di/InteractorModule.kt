package com.practicum.playlistmaker.di

import com.practicum.playlistmaker.presentation.player.MediaPlayerFactory
import com.practicum.playlistmaker.presentation.player.MediaPlayerFactoryImpl
import com.practicum.playlistmaker.presentation.search.domain.*
import com.practicum.playlistmaker.presentation.settings.domain.*
import org.koin.dsl.module

val interactorModule = module {
    single<SearchTracksInteractor> { SearchTracksInteractorImpl(get()) }
    single<SearchHistoryInteractor> { SearchHistoryInteractorImpl(get()) }
    single<SettingsInteractor> { SettingsInteractorImpl(get()) }

    factory<MediaPlayerFactory> { MediaPlayerFactoryImpl() }
}