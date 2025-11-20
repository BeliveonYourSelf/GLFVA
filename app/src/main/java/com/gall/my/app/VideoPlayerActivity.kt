package com.gall.my.app

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.viewpager2.widget.ViewPager2
import com.gall.my.app.adapters.VideoPagerAdapter
import com.gall.my.app.data.MediaFile
import com.gall.my.app.databinding.ActivityVideoPlayerBinding

//class VideoPlayerActivity : AppCompatActivity() {
//
//    private lateinit var playerView: PlayerView
//    private var player: ExoPlayer? = null
//    private var playWhenReady = true
//    private var currentPosition = 0L
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_video_player)
//
//        playerView = findViewById(R.id.playerView)
//        val video = intent.getParcelableExtra<MediaFile>("video")
//
//        video?.let {
//            initializePlayer(it.path)
//        }
//    }
//
//    private fun initializePlayer(videoPath: String) {
//        player = ExoPlayer.Builder(this).build().also { exoPlayer ->
//            playerView.player = exoPlayer
//
//            val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))
//            exoPlayer.setMediaItem(mediaItem)
//            exoPlayer.playWhenReady = playWhenReady
//            exoPlayer.seekTo(currentPosition)
//            exoPlayer.prepare()
//        }
//    }
//
//    override fun onStart() {
//        super.onStart()
//        if (player == null) {
//            val video = intent.getParcelableExtra<MediaFile>("video")
//            video?.let { initializePlayer(it.path) }
//        }
//    }
//
//    override fun onStop() {
//        super.onStop()
//        releasePlayer()
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        releasePlayer()
//    }
//
//    private fun releasePlayer() {
//        player?.let { exoPlayer ->
//            playWhenReady = exoPlayer.playWhenReady
//            currentPosition = exoPlayer.currentPosition
//            exoPlayer.release()
//        }
//        player = null
//    }
//}

class VideoPlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoPlayerBinding
    private lateinit var videoList: List<MediaFile>
    private lateinit var adapter: VideoPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        videoList = intent.getParcelableArrayListExtra<MediaFile>("videoList") ?: emptyList()
        val currentPosition = intent.getIntExtra("currentPosition", 0)

        adapter = VideoPagerAdapter(videoList)
        binding.viewPager.adapter = adapter

        binding.viewPager.setCurrentItem(currentPosition, false)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}