// ImageFragment.kt
package com.gall.my.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gall.my.app.ImageViewerActivity
import com.gall.my.app.R
import com.gall.my.app.adapters.ImageAdapter
import com.gall.my.app.data.MediaFile
import com.gall.my.app.utility.MediaUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ImageFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ImageAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_image, container, false)
        recyclerView = view.findViewById(R.id.recyclerView)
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
            val images = MediaUtils.getAllImages(requireContext())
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