package com.gall.my.app.repo

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.gall.my.app.data.MediaFileRepo
import com.gall.my.app.data.MediaFolderRepo

class MediaRepository(private val context: Context) {

    fun getAllFolders(): List<MediaFolderRepo> {
        val folderMap = mutableMapOf<String, MediaFolderRepo>()
        
        val projection = arrayOf(
            MediaStore.Files.FileColumns.BUCKET_ID,
            MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.MEDIA_TYPE
        )

        // Selection: Only Images or Videos
        val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE} = ?"
        val selectionArgs = arrayOf(
            MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
            MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
        )

        val cursor = context.contentResolver.query(
            MediaStore.Files.getContentUri("external"),
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
        )

        cursor?.use {
            val bucketIdCol = it.getColumnIndexOrThrow(MediaStore.Files.FileColumns.BUCKET_ID)
            val bucketNameCol = it.getColumnIndexOrThrow(MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME)
            val idCol = it.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val typeCol = it.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)

            while (it.moveToNext()) {
                val bucketId = it.getString(bucketIdCol) ?: continue
                val bucketName = it.getString(bucketNameCol) ?: "Unknown"
                val id = it.getLong(idCol)
                val mediaType = it.getInt(typeCol)

                // Construct URI based on type
                val contentUri = if (mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO) {
                    ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                } else {
                    ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                }

                // If folder exists, increment count. If not, create it.
                if (folderMap.containsKey(bucketId)) {
                    val existing = folderMap[bucketId]!!
                    folderMap[bucketId] = existing.copy(fileCount = existing.fileCount + 1)
                } else {
                    folderMap[bucketId] = MediaFolderRepo(bucketId, bucketName, contentUri.toString(), 1)
                }
            }
        }
        return folderMap.values.toList()
    }

    // 2. Fetch All Images
    fun getAllImages(): List<MediaFileRepo> {
        return queryMedia(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false)
    }

    // 3. Fetch All Videos
    fun getAllVideos(): List<MediaFileRepo> {
        return queryMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true)
    }

    // 4. Fetch Media inside a specific Folder
    fun getMediaByBucketId(bucketId: String): List<MediaFileRepo> {
        // Helper to merge image and video queries for a specific folder
        val images = queryMedia(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false, bucketId)
        val videos = queryMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, bucketId)
        return (images + videos).sortedByDescending { it.id } // Sort by newest
    }

    // Helper function to avoid code duplication
    private fun queryMedia(
        contentUri: android.net.Uri, 
        isVideo: Boolean, 
        bucketIdFilter: String? = null
    ): List<MediaFileRepo> {
        val mediaList = mutableListOf<MediaFileRepo>()
        
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.BUCKET_ID,
            MediaStore.MediaColumns.MIME_TYPE
        )

        val selection = if (bucketIdFilter != null) "${MediaStore.MediaColumns.BUCKET_ID} = ?" else null
        val selectionArgs = if (bucketIdFilter != null) arrayOf(bucketIdFilter) else null

        val cursor = context.contentResolver.query(
            contentUri,
            projection,
            selection,
            selectionArgs,
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        )

        cursor?.use {
            val idCol = it.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameCol = it.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val bucketCol = it.getColumnIndexOrThrow(MediaStore.MediaColumns.BUCKET_ID)
            val mimeCol = it.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)

            while (it.moveToNext()) {
                val id = it.getLong(idCol)
                val name = it.getString(nameCol) ?: ""
                val bucketId = it.getString(bucketCol) ?: ""
                val mimeType = it.getString(mimeCol) ?: ""
                
                val uri = ContentUris.withAppendedId(contentUri, id)

                mediaList.add(
                    MediaFileRepo(
                        id = id,
                        uriString = uri.toString(),
                        name = name,
                        mimeType = mimeType,
                        bucketId = bucketId,
                        isVideo = isVideo
                    )
                )
            }
        }
        return mediaList
    }
}