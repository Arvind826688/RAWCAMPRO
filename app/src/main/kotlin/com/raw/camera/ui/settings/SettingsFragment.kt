package com.raw.camera.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.raw.camera.R
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private lateinit var viewModel: SettingsViewModel
    
    private lateinit var valueResolution: TextView
    private lateinit var valueBitrate: TextView
    private lateinit var valueTheme: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)

        // Setup Toolbar
        view.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        bindViews(view)
        observeSettings()
        setupClickListeners(view)
    }

    private fun bindViews(view: View) {
        valueResolution = view.findViewById(R.id.value_resolution)
        valueBitrate = view.findViewById(R.id.value_bitrate)
        valueTheme = view.findViewById(R.id.value_theme)
    }

    private fun observeSettings() {
        lifecycleScope.launch {
            viewModel.resolution.collectLatest { res ->
                valueResolution.text = if (res == SettingsManager.RES_4K) "4K UHD" else "1080p FHD"
            }
        }
        
        lifecycleScope.launch {
            viewModel.bitrate.collectLatest { br ->
                valueBitrate.text = "$br Mbps"
            }
        }
        
        lifecycleScope.launch {
            viewModel.themeMode.collectLatest { theme ->
                valueTheme.text = theme.capitalize()
            }
        }
    }

    private fun setupClickListeners(view: View) {
        view.findViewById<View>(R.id.setting_resolution).setOnClickListener {
            showResolutionDialog()
        }
        
        view.findViewById<View>(R.id.setting_bitrate).setOnClickListener {
            showBitrateDialog()
        }
        
        view.findViewById<View>(R.id.setting_theme).setOnClickListener {
            showThemeDialog()
        }
    }
    
    private fun showResolutionDialog() {
        val options = arrayOf("1080p FHD", "4K UHD")
        val values = arrayOf(SettingsManager.RES_1080P, SettingsManager.RES_4K)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.pref_resolution)
            .setItems(options) { _, which ->
                viewModel.updateResolution(values[which])
            }
            .show()
    }

    private fun showBitrateDialog() {
        val options = arrayOf("Low (50 Mbps)", "High (100 Mbps)", "Extreme (200 Mbps)")
        val values = arrayOf(50, 100, 200)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.pref_bitrate)
            .setItems(options) { _, which ->
                viewModel.updateBitrate(values[which])
            }
            .show()
    }
    
    private fun showThemeDialog() {
        val options = arrayOf("System Default", "Light", "Dark")
        val values = arrayOf(SettingsManager.THEME_SYSTEM, SettingsManager.THEME_LIGHT, SettingsManager.THEME_DARK)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.pref_theme)
            .setItems(options) { _, which ->
                viewModel.updateTheme(values[which])
                // Theme change might require activity recreation or delegate to ThemeManager listener
            }
            .show()
    }

    private fun String.capitalize(): String {
        return this.replaceFirstChar { it.uppercase() }
    }
}
