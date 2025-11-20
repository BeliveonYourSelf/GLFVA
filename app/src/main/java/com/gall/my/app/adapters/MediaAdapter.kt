package com.gall.my.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gall.my.app.data.MediaFile
import com.gall.my.app.data.MediaType
import com.gall.my.app.databinding.ItemImageBinding
import com.gall.my.app.databinding.ItemMediaVideoBinding
import java.io.File

class MediaAdapter(
    private val onImageClick: ( Int, List<MediaFile>) -> Unit,
    private val onVideoClick: (Int,List<MediaFile>) -> Unit
) : ListAdapter<MediaFile, RecyclerView.ViewHolder>(MediaDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_IMAGE = 0
        private const val VIEW_TYPE_VIDEO = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position).type) {
            MediaType.IMAGE -> VIEW_TYPE_IMAGE
            MediaType.VIDEO -> VIEW_TYPE_VIDEO
            else -> VIEW_TYPE_IMAGE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            VIEW_TYPE_IMAGE -> {
                val binding = ItemImageBinding.inflate(inflater, parent, false)
                ImageViewHolder(binding)
            }

            VIEW_TYPE_VIDEO -> {
                val binding = ItemMediaVideoBinding.inflate(inflater, parent, false)
                VideoViewHolder(binding)
            }

            else -> {
                val binding = ItemImageBinding.inflate(inflater, parent, false)
                ImageViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)

        when (holder) {
            is ImageViewHolder -> holder.bind(item, position)
            is VideoViewHolder -> holder.bind(item)
        }
    }

    inner class ImageViewHolder(private val binding: ItemImageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(media: MediaFile, position: Int) {
            Glide.with(binding.imageView.context)
                .load(File(media.path))
                .centerCrop()
                .into(binding.imageView)

            binding.root.setOnClickListener {
                val imagesOnly = currentList.filter { it.type == MediaType.IMAGE }
                val imagePosition = imagesOnly.indexOf(media)
                onImageClick( imagePosition, imagesOnly)
            }
        }
    }

    inner class VideoViewHolder(private val binding: ItemMediaVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(media: MediaFile) {

            Glide.with(binding.thumbnail.context)
                .load(File(media.path))
                .centerCrop()
                .into(binding.thumbnail)

            binding.root.setOnClickListener {
                // Filter all videos
                val videosOnly = currentList.filter { it.type == MediaType.VIDEO }
                val videoPosition = videosOnly.indexOf(media)
                onVideoClick(videoPosition, videosOnly)
            }
        }
    }

    class MediaDiffCallback : DiffUtil.ItemCallback<MediaFile>() {
        override fun areItemsTheSame(oldItem: MediaFile, newItem: MediaFile): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MediaFile, newItem: MediaFile): Boolean {
            return oldItem == newItem
        }
    }
}
