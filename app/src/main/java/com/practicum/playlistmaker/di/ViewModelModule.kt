package com.practicum.playlistmaker.di

import com.practicum.playlistmaker.presentation.player.ui.PlayerViewModel
import com.practicum.playlistmaker.presentation.search.ui.SearchViewModel
import com.practicum.playlistmaker.presentation.settings.ui.SettingsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import com.practicum.playlistmaker.domain.models.Track
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { SearchViewModel(get(), get()) }
    viewModel { SettingsViewModel(get()) }

    // Для PlayerViewModel передаем Track через parametersOf
    viewModel { (track: Track) -> PlayerViewModel(track) }
}