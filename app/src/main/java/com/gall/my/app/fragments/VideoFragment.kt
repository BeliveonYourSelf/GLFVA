// VideoFragment.kt
package com.gall.my.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gall.my.app.R
import com.gall.my.app.VideoPlayerActivity
import com.gall.my.app.adapters.VideoAdapter
import com.gall.my.app.data.MediaFile
import com.gall.my.app.utility.MediaUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VideoFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: VideoAdapter
    private  lateinit var videoList  : List<MediaFile>
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_video, container, false)
        recyclerView = view.findViewById(R.id.recyclerView)
        setupRecyclerView()
        loadVideos()
        return view
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = GridLayoutManager(context, 2)
        adapter = VideoAdapter { video ->
            openVideoPlayer(video)
        }
        recyclerView.adapter = adapter
    }

    private fun loadVideos() {
        CoroutineScope(Dispatchers.IO).launch {
            videoList = MediaUtils.getAllVideos(requireContext())
            withContext(Dispatchers.Main) {
                adapter.submitList(videoList)
            }
        }
    }

//    private fun openVideoPlayer(video: MediaFile) {
//        val intent = Intent(requireContext(), VideoPlayerActivity::class.java)
//        intent.putExtra("video", video)
//        startActivity(intent)
//    }

    private fun openVideoPlayer(video: MediaFile) {
        val intent = Intent(requireContext(), VideoPlayerActivity::class.java)
        intent.putParcelableArrayListExtra("videoList", ArrayList(videoList))
        intent.putExtra("currentPosition", videoList.indexOf(video))
        startActivity(intent)
    }
}