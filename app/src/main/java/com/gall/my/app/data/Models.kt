package com.gall.my.app.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MediaFolder(
    val name: String,
    val path: String,
    val mediaCount: Int,
    val thumbnailPath: String?
) : Parcelable

@Parcelize
data class MediaFile(
    val id: Long,
    val name: String,
    val path: String,
    val size: Long,
    val dateAdded: Long,
    val type: MediaType
) : Parcelable

enum class MediaType {
    IMAGE, VIDEO, DOCUMENT, OTHER
}