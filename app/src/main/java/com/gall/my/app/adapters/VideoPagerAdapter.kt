package com.gall.my.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.RecyclerView
import com.gall.my.app.data.MediaFile
import com.gall.my.app.databinding.ItemVideoPlayerBinding

class VideoPagerAdapter(
    private val videoList: List<MediaFile>,
) : RecyclerView.Adapter<VideoPagerAdapter.VideoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoPlayerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(videoList[position])
    }

    override fun getItemCount() = videoList.size

    override fun onViewRecycled(holder: VideoViewHolder) {
        super.onViewRecycled(holder)
        holder.release()
    }
    inner class VideoViewHolder(private val binding: ItemVideoPlayerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var player: ExoPlayer? = null
        fun bind(video: MediaFile) {
            player?.release()
            player = ExoPlayer.Builder(itemView.context).build()
            binding.playerView.player = player

            // Prepare media
            val mediaItem = MediaItem.fromUri(video.path)
            player?.apply {
                setMediaItem(mediaItem)
                prepare()
                playWhenReady = true
            }
        }

        fun release() {
            player?.release()
            player = null
        }
    }
}