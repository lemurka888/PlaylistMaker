package com.practicum.playlistmaker.di

import com.practicum.playlistmaker.presentation.player.ui.PlayerViewModel
import com.practicum.playlistmaker.presentation.search.ui.SearchViewModel
import com.practicum.playlistmaker.presentation.settings.ui.SettingsViewModel
import com.practicum.playlistmaker.presentation.mediateka.PlaylistsViewModel
import com.practicum.playlistmaker.presentation.mediateka.FavoritesViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import com.practicum.playlistmaker.domain.models.Track
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { SearchViewModel(get(), get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { (track: Track) -> PlayerViewModel(track,get()) }

    viewModel { PlaylistsViewModel() }
    viewModel { FavoritesViewModel() }
}