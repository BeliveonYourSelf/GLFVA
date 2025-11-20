// FolderFragment.kt
package com.gall.my.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagallery.FolderContentFragment2
import com.gall.my.app.R
import com.gall.my.app.adapters.FolderAdapter
import com.gall.my.app.data.MediaFolder
import com.gall.my.app.databinding.FragmentFolderBinding
import com.gall.my.app.utility.MediaUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FolderFragment : Fragment() {

    private lateinit var binding: FragmentFolderBinding
    private lateinit var adapter: FolderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFolderBinding.inflate(inflater, container, false)
        setupRecyclerView()
        loadFolders()
        return binding.root
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = GridLayoutManager(context, 2)
        adapter = FolderAdapter { folder ->
            openFolderContent(folder)
        }
        binding.recyclerView.adapter = adapter
    }

    private fun loadFolders() {
        CoroutineScope(Dispatchers.IO).launch {
            val folders = MediaUtils.getAllFolders(requireContext())
            withContext(Dispatchers.Main) {
                adapter.submitList(folders)
            }
        }
    }

    private fun openFolderContent(folder: MediaFolder) {
        val fragment = FolderContentFragment2.newInstance(folder)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }
}