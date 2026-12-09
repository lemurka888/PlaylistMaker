package com.practicum.playlistmaker.di

import com.practicum.playlistmaker.domain.api.TrackRepository
import com.practicum.playlistmaker.data.repository.TrackRepositoryImpl
import com.practicum.playlistmaker.presentation.search.data.SearchHistoryRepositoryImpl
import com.practicum.playlistmaker.presentation.search.domain.SearchHistoryRepository
import com.practicum.playlistmaker.presentation.settings.data.SettingsRepositoryImpl
import com.practicum.playlistmaker.presentation.settings.domain.SettingsRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<TrackRepository> { TrackRepositoryImpl(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get(), get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
}