// VideoAdapter.kt
package com.gall.my.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gall.my.app.data.MediaFile
import com.gall.my.app.databinding.ItemVideoBinding
import java.io.File

class VideoAdapter(
    private val onVideoClick: (MediaFile) -> Unit,
) : ListAdapter<MediaFile, VideoAdapter.VideoViewHolder>(VideoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VideoViewHolder(
        private val binding: ItemVideoBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(video: MediaFile) {
            binding.videoName.text = video.name

            Glide.with(binding.thumbnail.context)
                .load(File(video.path))
                .centerCrop()
                .into(binding.thumbnail)

            binding.root.setOnClickListener {
                onVideoClick(video)
            }
        }
    }

    class VideoDiffCallback : DiffUtil.ItemCallback<MediaFile>() {
        override fun areItemsTheSame(oldItem: MediaFile, newItem: MediaFile): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MediaFile, newItem: MediaFile): Boolean {
            return oldItem == newItem
        }
    }
}