// FolderAdapter.kt
package com.gall.my.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gall.my.app.R
import com.gall.my.app.data.MediaFolder
import com.gall.my.app.databinding.ItemFolderBinding
import java.io.File

class FolderAdapter(
    private val onFolderClick: (MediaFolder) -> Unit
) : ListAdapter<MediaFolder, FolderAdapter.FolderViewHolder>(FolderDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FolderViewHolder {
        val binding = ItemFolderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FolderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FolderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FolderViewHolder(
        private val binding: ItemFolderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(folder: MediaFolder) {
            binding.folderName.text = folder.name
            binding.mediaCount.text = "${folder.mediaCount} items"

            folder.thumbnailPath?.let {
                Glide.with(binding.thumbnail.context)
                    .load(File(it))
                    .centerCrop()
                    .into(binding.thumbnail)
            }

            binding.root.setOnClickListener {
                onFolderClick(folder)
            }
        }
    }

    class FolderDiffCallback : DiffUtil.ItemCallback<MediaFolder>() {
        override fun areItemsTheSame(oldItem: MediaFolder, newItem: MediaFolder): Boolean {
            return oldItem.path == newItem.path
        }

        override fun areContentsTheSame(oldItem: MediaFolder, newItem: MediaFolder): Boolean {
            return oldItem == newItem
        }
    }
}