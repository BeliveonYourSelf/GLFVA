// FolderContentFragment.kt
package com.example.mediagallery

import android.content.Intent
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
import com.gall.my.app.VideoPlayerActivity
import com.gall.my.app.adapters.MediaAdapter
import com.gall.my.app.data.MediaFile
import com.gall.my.app.data.MediaFolder
import com.gall.my.app.databinding.FragmentFolderContentBinding
import com.gall.my.app.utility.MediaUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FolderContentFragment2 : Fragment() {

    private lateinit var binding: FragmentFolderContentBinding

    private lateinit var adapter: MediaAdapter
    private lateinit var folder: MediaFolder

    companion object {
        fun newInstance(folder: MediaFolder): FolderContentFragment2 {
            val fragment = FolderContentFragment2()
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
    ): View {

        binding = FragmentFolderContentBinding.inflate(inflater, container, false)
        folder = arguments?.getParcelable("folder")!!

        binding.titleText.text = folder.name

        setupRecyclerView()
        loadImages()

        return binding.root
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = GridLayoutManager(context, 3)

        adapter = MediaAdapter(
            onImageClick = { position, allImages ->
                openImageViewer(position, allImages)
            },
            onVideoClick = { indexOfVideo, allVideos ->
                openVideoPlayer(indexOfVideo, allVideos)
            }
        )

        binding.recyclerView.adapter = adapter
    }

    private fun loadImages() {
        CoroutineScope(Dispatchers.IO).launch {
            val mediaFiles =
                MediaUtils.getAllMediaFromFolder(requireContext(), folder.path)

            withContext(Dispatchers.Main) {
                adapter.submitList(mediaFiles)
            }
        }
    }

    private fun openImageViewer(position: Int, allImages: List<MediaFile>) {
        val intent = Intent(requireContext(), ImageViewerActivity::class.java)
        intent.putExtra("position", position)
        intent.putParcelableArrayListExtra("images", ArrayList(allImages))
        startActivity(intent)
    }

    private fun openVideoPlayer(position: Int, allVideos: List<MediaFile>) {
        val intent = Intent(requireContext(), VideoPlayerActivity::class.java)
        intent.putExtra("currentPosition", position)
        intent.putParcelableArrayListExtra("videoList", ArrayList(allVideos))
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}
