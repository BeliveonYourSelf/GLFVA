// ImageAdapter.kt
package com.gall.my.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gall.my.app.R
import com.gall.my.app.data.MediaFile
import com.gall.my.app.databinding.ItemImageBinding
import java.io.File

class ImageAdapter(
    private val onImageClick: (MediaFile, Int, List<MediaFile>) -> Unit
) : ListAdapter<MediaFile, ImageAdapter.ImageViewHolder>(ImageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding = ItemImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class ImageViewHolder(
        private val binding: ItemImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(image: MediaFile, position: Int) {
            Glide.with(binding.imageView.context)
                .load(File(image.path))
                .centerCrop()
                .into(binding.imageView)

            binding.root.setOnClickListener {
                onImageClick(image, position, currentList)
            }
        }
    }

    class ImageDiffCallback : DiffUtil.ItemCallback<MediaFile>() {
        override fun areItemsTheSame(oldItem: MediaFile, newItem: MediaFile): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MediaFile, newItem: MediaFile): Boolean {
            return oldItem == newItem
        }
    }
}