// MediaUtils.kt
package com.gall.my.app.utility

import android.content.Context
import android.provider.MediaStore
import com.gall.my.app.data.MediaFile
import com.gall.my.app.data.MediaFolder
import com.gall.my.app.data.MediaType

object MediaUtils {

    fun getAllFolders(context: Context): List<MediaFolder> {
        val folders = mutableMapOf<String, MediaFolder>()
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DATE_ADDED
        )

        val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE} = ?"
        val selectionArgs = arrayOf(
            MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
            MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
        )

        context.contentResolver.query(
            MediaStore.Files.getContentUri("external"),
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
        )?.use { cursor ->
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)

            while (cursor.moveToNext()) {
                val path = cursor.getString(dataColumn)
                val folderPath = path.substringBeforeLast("/")
                val folderName = folderPath.substringAfterLast("/")

                if (folders.containsKey(folderPath)) {
                    val existing = folders[folderPath]!!
                    folders[folderPath] = existing.copy(mediaCount = existing.mediaCount + 1)
                } else {
                    folders[folderPath] = MediaFolder(
                        name = folderName,
                        path = folderPath,
                        mediaCount = 1,
                        thumbnailPath = path
                    )
                }
            }
        }

        return folders.values.toList()
    }

    fun getAllImages(context: Context): List<MediaFile> {
        val images = mutableListOf<MediaFile>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED
        )

        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                images.add(
                    MediaFile(
                        id = cursor.getLong(idColumn),
                        name = cursor.getString(nameColumn),
                        path = cursor.getString(dataColumn),
                        size = cursor.getLong(sizeColumn),
                        dateAdded = cursor.getLong(dateColumn),
                        type = MediaType.IMAGE
                    )
                )
            }
        }

        return images
    }

    fun getAllVideos(context: Context): List<MediaFile> {
        val videos = mutableListOf<MediaFile>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED
        )

        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                videos.add(
                    MediaFile(
                        id = cursor.getLong(idColumn),
                        name = cursor.getString(nameColumn),
                        path = cursor.getString(dataColumn),
                        size = cursor.getLong(sizeColumn),
                        dateAdded = cursor.getLong(dateColumn),
                        type = MediaType.VIDEO
                    )
                )
            }
        }

        return videos
    }

    fun getImagesFromFolder(context: Context, folderPath: String): List<MediaFile> {
        val images = mutableListOf<MediaFile>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED
        )

        val selection = "${MediaStore.Images.Media.DATA} LIKE ?"
        val selectionArgs = arrayOf("$folderPath/%")

        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val path = cursor.getString(dataColumn)
                if (path.substringBeforeLast("/") == folderPath) {
                    images.add(
                        MediaFile(
                            id = cursor.getLong(idColumn),
                            name = cursor.getString(nameColumn),
                            path = path,
                            size = cursor.getLong(sizeColumn),
                            dateAdded = cursor.getLong(dateColumn),
                            type = MediaType.IMAGE
                        )
                    )
                }
            }
        }

        return images
    }

    fun getAllMediaFromFolder(context: Context, folderPath: String): List<MediaFile> {
        val mediaList = mutableListOf<MediaFile>()

        // Get images from folder
        val imageProjection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED
        )

        val imageSelection = "${MediaStore.Images.Media.DATA} LIKE ?"
        val imageSelectionArgs = arrayOf("$folderPath/%")

        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            imageProjection,
            imageSelection,
            imageSelectionArgs,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val path = cursor.getString(dataColumn)
                if (path.substringBeforeLast("/") == folderPath) {
                    mediaList.add(
                        MediaFile(
                            id = cursor.getLong(idColumn),
                            name = cursor.getString(nameColumn),
                            path = path,
                            size = cursor.getLong(sizeColumn),
                            dateAdded = cursor.getLong(dateColumn),
                            type = MediaType.IMAGE
                        )
                    )
                }
            }
        }

        // Get videos from folder
        val videoProjection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED
        )

        val videoSelection = "${MediaStore.Video.Media.DATA} LIKE ?"
        val videoSelectionArgs = arrayOf("$folderPath/%")

        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            videoProjection,
            videoSelection,
            videoSelectionArgs,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val path = cursor.getString(dataColumn)
                if (path.substringBeforeLast("/") == folderPath) {
                    mediaList.add(
                        MediaFile(
                            id = cursor.getLong(idColumn),
                            name = cursor.getString(nameColumn),
                            path = path,
                            size = cursor.getLong(sizeColumn),
                            dateAdded = cursor.getLong(dateColumn),
                            type = MediaType.VIDEO
                        )
                    )
                }
            }
        }

        // Sort by date added (newest first)
        return mediaList.sortedByDescending { it.dateAdded }
    }
}