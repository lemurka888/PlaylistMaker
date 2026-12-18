package com.practicum.playlistmaker.presentation.search.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.player.ui.PlayerFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class SearchFragment : Fragment() {

    companion object {
        private const val SEARCH_DEBOUNCE_DELAY = 2000L
        private const val CLICK_DEBOUNCE_DELAY = 1000L
        private const val KEY_SEARCH_QUERY = "SEARCH_QUERY"
    }

    private val viewModel: SearchViewModel by viewModel()

    private lateinit var searchEditText: EditText
    private lateinit var btnClearSearch: ImageView
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyPlaceholder: View
    private lateinit var errorPlaceholder: View
    private lateinit var retryBtn: Button
    private lateinit var historyContainer: View
    private lateinit var youSearch: TextView
    private lateinit var rvHistory: RecyclerView
    private lateinit var btnClearHistory: Button
    private lateinit var adapter: TrackAdapter
    private lateinit var historyAdapter: TrackAdapter
    private lateinit var progressBar: ProgressBar

    private val handler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable {
        val query = searchEditText.text.toString().trim()
        if (query.isNotEmpty()) {
            viewModel.search(query)
        }
    }
    private var isClickAllowed = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchEditText = view.findViewById(R.id.searchEditText)
        btnClearSearch = view.findViewById(R.id.btnClearSearch)
        recyclerView = view.findViewById(R.id.rvTracks)
        emptyPlaceholder = view.findViewById(R.id.emptyPlaceholder)
        errorPlaceholder = view.findViewById(R.id.errorPlaceholder)
        retryBtn = view.findViewById(R.id.retryBtn)
        progressBar = view.findViewById(R.id.progressBar)
        historyContainer = view.findViewById(R.id.historyContainer)
        youSearch = view.findViewById(R.id.youSearch)
        rvHistory = view.findViewById(R.id.rvHistory)
        btnClearHistory = view.findViewById(R.id.btnClearHistory)

        adapter = TrackAdapter(
            tracks = emptyList(),
            onItemClick = { track ->
                    openPlayer(track)
                    viewModel.onTrackClicked(track)
            }
        )
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        historyAdapter = TrackAdapter(
            tracks = emptyList(),
            onItemClick = { track ->
                    openPlayer(track)
                    viewModel.onTrackClicked(track)
            }
        )
        rvHistory.adapter = historyAdapter
        rvHistory.layoutManager = LinearLayoutManager(requireContext())

        viewModel.searchState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is SearchViewModel.SearchState.Empty -> {
                    progressBar.visibility = View.GONE
                    recyclerView.visibility = View.GONE
                    emptyPlaceholder.visibility = View.GONE
                    errorPlaceholder.visibility = View.GONE
                    if (state.historyVisible) {
                        historyContainer.visibility = View.VISIBLE
                        historyAdapter.updateTracks(state.history)
                    } else {
                        historyContainer.visibility = View.GONE
                    }
                }
                is SearchViewModel.SearchState.Loading -> {
                    hideAll()
                    progressBar.visibility = View.VISIBLE
                    historyContainer.visibility = View.GONE
                }
                is SearchViewModel.SearchState.Success -> {
                    progressBar.visibility = View.GONE
                    historyContainer.visibility = View.GONE
                    showTracks(state.tracks)
                }
                is SearchViewModel.SearchState.Error -> {
                    progressBar.visibility = View.GONE
                    historyContainer.visibility = View.GONE
                    showError()
                }
            }
        }

        btnClearHistory.setOnClickListener {
            viewModel.clearHistory()
            historyAdapter.updateTracks(emptyList())
            historyContainer.visibility = View.GONE
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateClearButtonVisibility()
            }
            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty()) {
                    recyclerView.visibility = View.GONE
                    emptyPlaceholder.visibility = View.GONE
                    errorPlaceholder.visibility = View.GONE
                    viewModel.onSearchFieldFocusChanged(searchEditText.hasFocus(), true)
                } else {
                    historyContainer.visibility = View.GONE
                    searchDebounce()
                }
            }
        })

        searchEditText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && searchEditText.text.isNullOrEmpty()) {
                viewModel.onSearchFieldFocusChanged(hasFocus, true)
            } else {
                historyContainer.visibility = View.GONE
            }
        }

        searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                val query = searchEditText.text.toString().trim()
                if (query.isNotEmpty()) {
                    viewModel.search(query)
                    hideKeyboard()
                }
                true
            } else false
        }

        btnClearSearch.setOnClickListener {
            searchEditText.text.clear()
            searchEditText.clearFocus()
            hideKeyboard()
            viewModel.onSearchFieldFocusChanged(false, true)
        }

        retryBtn.setOnClickListener {
            searchEditText.clearFocus()
            hideKeyboard()
            val query = searchEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                viewModel.search(query)
            }
        }

        if (savedInstanceState != null) {
            val savedText = savedInstanceState.getString(KEY_SEARCH_QUERY, "")
            searchEditText.setText(savedText)
            updateClearButtonVisibility()
            searchEditText.clearFocus()
            hideKeyboard()
        }
    }

    private fun openPlayer(track: com.practicum.playlistmaker.domain.models.Track) {
        val bundle = bundleOf(PlayerFragment.ARG_TRACK to track)
        findNavController().navigate(R.id.action_searchFragment_to_playerFragment, bundle)
    }

    private fun searchDebounce() {
        handler.removeCallbacks(searchRunnable)
        handler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_DELAY)
    }

    private fun clickDebounce(): Boolean {
        val current = isClickAllowed
        if (isClickAllowed) {
            isClickAllowed = false
            handler.postDelayed({ isClickAllowed = true }, CLICK_DEBOUNCE_DELAY)
        }
        return current
    }

    override fun onResume() {
        super.onResume()
        if (searchEditText.text.isNullOrEmpty()) {
            viewModel.onSearchFieldFocusChanged(searchEditText.hasFocus(), true)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(searchRunnable)
        handler.removeCallbacksAndMessages(null)
    }

    private fun showTracks(tracks: List<com.practicum.playlistmaker.domain.models.Track>) {
        adapter.updateTracks(tracks)
        recyclerView.visibility = View.VISIBLE
        emptyPlaceholder.visibility = View.GONE
        errorPlaceholder.visibility = View.GONE
        historyContainer.visibility = View.GONE
    }

    private fun showError() {
        errorPlaceholder.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyPlaceholder.visibility = View.GONE
    }

    private fun hideAll() {
        recyclerView.visibility = View.GONE
        emptyPlaceholder.visibility = View.GONE
        errorPlaceholder.visibility = View.GONE
        progressBar.visibility = View.GONE
    }

    private fun updateClearButtonVisibility() {
        val text = searchEditText.text.toString()
        btnClearSearch.visibility = if (text.isNotEmpty()) View.VISIBLE else View.GONE
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchEditText.windowToken, 0)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SEARCH_QUERY, searchEditText.text.toString())
    }
}