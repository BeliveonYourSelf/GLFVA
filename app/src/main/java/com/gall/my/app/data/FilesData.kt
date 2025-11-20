package com.gall.my.app.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MediaFileRepo(
    val id: Long,
    val uriString: String, // Storing as String to be Parcelable safe
    val name: String,
    val mimeType: String,
    val bucketId: String,
    val isVideo: Boolean,
    var isFavorite: Boolean = false // For UI state
) : Parcelable

// Represents a Folder
data class MediaFolderRepo(
    val id: String, // Bucket ID
    val name: String,
    val firstFileUri: String, // For the thumbnail
    val fileCount: Int
)