package com.practicum.playlistmaker.presentation.player.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.models.Track
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.Locale

class PlayerFragment : Fragment() {

    private val viewModel: PlayerViewModel by viewModel {
        val track = requireArguments().getSerializable(ARG_TRACK) as? Track
            ?: throw IllegalStateException("Track must not be null")
        parametersOf(track)
    }

    private lateinit var playButton: ImageView
    private lateinit var tvCurrentTime: TextView
    private lateinit var btnBack: ImageView
    private lateinit var ivCover: ImageView
    private lateinit var tvTrackName: TextView
    private lateinit var tvArtistName: TextView
    private lateinit var tvDurationValue: TextView
    private lateinit var tvAlbumLabel: TextView
    private lateinit var tvAlbumValue: TextView
    private lateinit var tvReleaseDate: TextView
    private lateinit var tvReleaseValue: TextView
    private lateinit var tvGenreValue: TextView
    private lateinit var tvCountryValue: TextView

    private val dateFormat by lazy { SimpleDateFormat("mm:ss", Locale.getDefault()) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_player, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Инициализация View
        btnBack = view.findViewById(R.id.btnBack)
        ivCover = view.findViewById(R.id.ivCover)
        tvTrackName = view.findViewById(R.id.tvTrackName)
        tvArtistName = view.findViewById(R.id.tvArtistName)
        tvDurationValue = view.findViewById(R.id.tvDurationValue)
        tvAlbumLabel = view.findViewById(R.id.tvAlbumLabel)
        tvAlbumValue = view.findViewById(R.id.tvAlbumValue)
        tvReleaseDate = view.findViewById(R.id.tvReleaseDate)
        tvReleaseValue = view.findViewById(R.id.tvReleaseValue)
        tvGenreValue = view.findViewById(R.id.tvGenreValue)
        tvCountryValue = view.findViewById(R.id.tvCountryValue)
        playButton = view.findViewById(R.id.btnPlay)
        tvCurrentTime = view.findViewById(R.id.tvCurrentTime)

        val track = requireArguments().getSerializable(ARG_TRACK) as? Track
        if (track != null) {
            bindTrack(track)
        }

        // Подписка на LiveData
        viewModel.playerState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is PlayerViewModel.PlayerState.Prepared -> {
                    playButton.isEnabled = true
                    playButton.setImageResource(R.drawable.ic_play)
                    tvCurrentTime.text = state.currentTime
                }
                is PlayerViewModel.PlayerState.Playing -> {
                    playButton.setImageResource(R.drawable.ic_pause)
                    tvCurrentTime.text = state.currentTime
                }
                is PlayerViewModel.PlayerState.Paused -> {
                    playButton.setImageResource(R.drawable.ic_play)
                    tvCurrentTime.text = state.currentTime
                }
                is PlayerViewModel.PlayerState.Error -> {
                    playButton.isEnabled = false
                }
                is PlayerViewModel.PlayerState.Default -> {
                    playButton.isEnabled = false
                }
            }
        }

        playButton.setOnClickListener {
            viewModel.playbackControl()
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.pausePlayer()
    }

    private fun bindTrack(track: Track) {
        tvTrackName.text = track.trackName ?: "—"
        tvArtistName.text = track.artistName ?: "—"
        tvDurationValue.text = formatDuration(track.trackTimeMillis)

        if (!track.collectionName.isNullOrEmpty()) {
            tvAlbumLabel.visibility = View.VISIBLE
            tvAlbumValue.visibility = View.VISIBLE
            tvAlbumValue.text = track.collectionName
        } else {
            tvAlbumLabel.visibility = View.GONE
            tvAlbumValue.visibility = View.GONE
        }

        val year = track.releaseDate?.take(4)
        val yearInt = year?.toIntOrNull()
        if (yearInt != null && yearInt > 0) {
            tvReleaseDate.visibility = View.VISIBLE
            tvReleaseValue.visibility = View.VISIBLE
            tvReleaseValue.text = yearInt.toString()
        } else {
            tvReleaseDate.visibility = View.GONE
            tvReleaseValue.visibility = View.GONE
        }

        tvGenreValue.text = track.primaryGenreName ?: "—"
        tvCountryValue.text = track.country ?: "—"

        val radius = resources.getDimensionPixelSize(R.dimen.cover_radius_player)
        Glide.with(this)
            .load(track.getCoverArtwork())
            .centerCrop()
            .transform(RoundedCorners(radius))
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(ivCover)
    }

    private fun formatDuration(millis: Long?): String {
        if (millis == null || millis < 0) return "00:00"
        return dateFormat.format(millis)
    }

    companion object {
        const val ARG_TRACK = "track"
    }
}