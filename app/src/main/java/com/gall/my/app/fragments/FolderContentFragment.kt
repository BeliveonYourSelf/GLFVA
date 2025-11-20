// FolderContentFragment.kt
package com.gall.my.app.fragments

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gall.my.app.ImageViewerActivity
import com.gall.my.app.R
import com.gall.my.app.adapters.ImageAdapter
import com.gall.my.app.data.MediaFile
import com.gall.my.app.data.MediaFolder
import com.gall.my.app.utility.MediaUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FolderContentFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var titleText: TextView
    private lateinit var adapter: ImageAdapter
    private lateinit var folder: MediaFolder

    companion object {
        fun newInstance(folder: MediaFolder): FolderContentFragment {
            val fragment = FolderContentFragment()
            val args = Bundle()
            args.putParcelable("folder", folder)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_folder_content, container, false)
        folder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("folder",MediaFolder::class.java)
                ?: throw IllegalStateException("MediaFolder is required but was not provided")
        }else{
            arguments?.getParcelable("folder")
                ?: throw IllegalStateException("MediaFolder is required but was not provided")
        }

        recyclerView = view.findViewById(R.id.recyclerView)
        titleText = view.findViewById(R.id.titleText)
        
        titleText.text = folder.name
        setupRecyclerView()
        loadImages()
        
        return view
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = GridLayoutManager(context, 3)
        adapter = ImageAdapter { image, position, allImages ->
            openImageViewer(position, allImages)
        }
        recyclerView.adapter = adapter
    }

    private fun loadImages() {
        CoroutineScope(Dispatchers.IO).launch {
            val images = MediaUtils.getImagesFromFolder(requireContext(), folder.path)
            withContext(Dispatchers.Main) {
                adapter.submitList(images)
            }
        }
    }

    private fun openImageViewer(position: Int, images: List<MediaFile>) {
        val intent = Intent(requireContext(), ImageViewerActivity::class.java)
        intent.putExtra("position", position)
        intent.putParcelableArrayListExtra("images", ArrayList(images))
        startActivity(intent)
    }
}