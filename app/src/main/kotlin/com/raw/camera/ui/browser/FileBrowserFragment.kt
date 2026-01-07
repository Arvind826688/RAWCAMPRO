package com.raw.camera.ui.browser

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.raw.camera.R
import java.io.File

class FileBrowserFragment : Fragment() {

    // Placeholder adapter since we are defining structure
    // Real implementation needs robust DiffUtil and async loading
    class FileAdapter(private val files: List<File>) : RecyclerView.Adapter<FileAdapter.ViewHolder>() {
        
        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.file_name)
            val size: TextView = view.findViewById(R.id.file_size)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_file, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val file = files[position]
            holder.name.text = file.name
            val sizeMb = file.length() / (1024.0 * 1024.0)
            holder.size.text = String.format("%.1f MB", sizeMb)
        }

        override fun getItemCount() = files.size
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_file_browser, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Get files from OutputFileManager
        val outputDir = requireContext().getExternalFilesDir(null) ?: requireContext().filesDir
        val outputFileManager = com.raw.camera.encoding.OutputFileManager(outputDir)
        val files = outputFileManager.getFiles()
        
        val recyclerView: RecyclerView = view.findViewById(R.id.files_recycler_view)
        val emptyView: TextView = view.findViewById(R.id.empty_view)
        
        if (files.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            recyclerView.adapter = FileAdapter(files)
        }
    }
}
