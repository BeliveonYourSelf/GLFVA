package com.gall.my.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.gall.my.app.data.MediaFileRepo
import com.gall.my.app.data.MediaFolderRepo
import com.gall.my.app.repo.MediaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MediaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediaRepository(application)

    // LiveData for UI
    private val _folders = MutableLiveData<List<MediaFolderRepo>>()
    val folders: LiveData<List<MediaFolderRepo>> = _folders

    private val _images = MutableLiveData<List<MediaFileRepo>>()
    val images: LiveData<List<MediaFileRepo>> = _images

    private val _videos = MutableLiveData<List<MediaFileRepo>>()
    val videos: LiveData<List<MediaFileRepo>> = _videos

    private val _folderContent = MutableLiveData<List<MediaFileRepo>>()
    val folderContent: LiveData<List<MediaFileRepo>> = _folderContent

    // Load everything initially
    fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            _folders.postValue(repository.getAllFolders())
            _images.postValue(repository.getAllImages())
            _videos.postValue(repository.getAllVideos())
        }
    }

    // Load specific folder content
    fun loadFolderContent(bucketId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _folderContent.postValue(repository.getMediaByBucketId(bucketId))
        }
    }
}