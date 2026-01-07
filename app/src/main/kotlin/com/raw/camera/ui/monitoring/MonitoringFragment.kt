package com.raw.camera.ui.monitoring

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.raw.camera.R

class MonitoringFragment : Fragment() {

    private lateinit var viewModel: MonitoringViewModel
    
    // Manual binding
    private lateinit var fpsValue: TextView
    private lateinit var fpsProgress: ProgressBar
    private lateinit var bitrateValue: TextView
    private lateinit var bitrateProgress: ProgressBar
    private lateinit var tempValue: TextView
    private lateinit var tempProgress: ProgressBar
    private lateinit var framesEncoded: TextView
    private lateinit var fileSize: TextView
    private lateinit var bufferUtil: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_monitoring, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(MonitoringViewModel::class.java)
        
        bindViews(view)
        observeMetrics()
    }
    
    private fun bindViews(view: View) {
        fpsValue = view.findViewById(R.id.fps_value)
        fpsProgress = view.findViewById(R.id.fps_progress)
        bitrateValue = view.findViewById(R.id.bitrate_value)
        bitrateProgress = view.findViewById(R.id.bitrate_progress)
        tempValue = view.findViewById(R.id.temperature_value)
        tempProgress = view.findViewById(R.id.temperature_progress)
        framesEncoded = view.findViewById(R.id.frames_encoded_value)
        fileSize = view.findViewById(R.id.file_size_value)
        bufferUtil = view.findViewById(R.id.buffer_utilization_value)
    }

    private fun observeMetrics() {
        viewModel.metrics.observe(viewLifecycleOwner) { m ->
            fpsValue.text = String.format("%.1f", m.fps)
            fpsProgress.progress = m.fps.toInt()
            
            bitrateValue.text = "${m.bitrateMbps} Mbps"
            bitrateProgress.progress = m.bitrateMbps
            
            tempValue.text = "${m.temperatureC}°C"
            tempProgress.progress = m.temperatureC
            
            framesEncoded.text = m.framesEncoded.toString()
            fileSize.text = String.format("%.1f MB", m.fileSizeMb)
            bufferUtil.text = "${m.bufferUtilization}%"
        }
    }
}
