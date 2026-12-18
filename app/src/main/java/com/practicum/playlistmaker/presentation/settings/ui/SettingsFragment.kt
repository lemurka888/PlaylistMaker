package com.practicum.playlistmaker.presentation.settings.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.practicum.playlistmaker.App
import com.practicum.playlistmaker.R
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment() {

    private val viewModel: SettingsViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnShare = view.findViewById<LinearLayout>(R.id.btnShare)
        val btnSupport = view.findViewById<LinearLayout>(R.id.btnSupport)
        val btnUserAgree = view.findViewById<LinearLayout>(R.id.btnUserAgree)
        val switchDarkTheme = view.findViewById<SwitchMaterial>(R.id.switchDarkTheme)

        viewModel.isDarkTheme.observe(viewLifecycleOwner) { isDark ->
            switchDarkTheme.isChecked = isDark
            (requireActivity().application as App).switchTheme(isDark)
        }

        switchDarkTheme.setOnCheckedChangeListener { _, checked ->
            viewModel.toggleTheme(checked)
        }

        btnShare.setOnClickListener {
            val message = getString(R.string.share_message)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_message)))
        }

        btnSupport.setOnClickListener {
            val supportIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(getString(R.string.support_email)))
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.support_subject))
                putExtra(Intent.EXTRA_TEXT, getString(R.string.support_body))
            }
            startActivity(supportIntent)
        }

        btnUserAgree.setOnClickListener {
            val url = getString(R.string.user_agree_url)
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }
    }
}