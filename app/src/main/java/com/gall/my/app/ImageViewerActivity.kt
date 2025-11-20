// ImageViewerActivity.kt
package com.gall.my.app

import android.os.Build
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.gall.my.app.data.MediaFile
import com.gall.my.app.utility.FavoriteManager
import com.gall.my.app.utility.FavoriteManager2
import kotlinx.coroutines.launch

class ImageViewerActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var favoriteButton: ImageButton
    private lateinit var images: List<MediaFile>
    private var currentPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_viewer)

        viewPager = findViewById(R.id.viewPager)
        favoriteButton = findViewById(R.id.favoriteButton)

        images = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra("images", MediaFile::class.java) ?: emptyList()
        }else{
            intent.getParcelableArrayListExtra("images") ?: emptyList()
        }
        currentPosition = intent.getIntExtra("position", 0)

        setupViewPager()
        setupFavoriteButton()

    }

    private fun setupViewPager() {
        val adapter = ImagePagerAdapter(images)
        viewPager.adapter = adapter
        viewPager.setCurrentItem(currentPosition, false)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPosition = position
                updateFavoriteButton()
            }
        })

        updateFavoriteButton()
    }

//    private fun setupFavoriteButton() {
//        favoriteButton.setOnClickListener {
//            val currentImage = images[currentPosition]
//            val isFav = FavoriteManager.toggleFavorite(this, currentImage.path)
//            updateFavoriteButton()
//        }
//    }
//
//    private fun updateFavoriteButton() {
//        val currentImage = images[currentPosition]
//        val isFavorite = FavoriteManager.isFavorite(this, currentImage.path)
//
//        if (isFavorite) {
//            favoriteButton.setImageResource(android.R.drawable.star_big_on)
//            favoriteButton.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_orange_light))
//        } else {
//            favoriteButton.setImageResource(android.R.drawable.star_big_off)
//            favoriteButton.setColorFilter(ContextCompat.getColor(this, android.R.color.white))
//        }
//    }

    private fun setupFavoriteButton() {
        favoriteButton.setOnClickListener {
            val currentImage = images[currentPosition]
            lifecycleScope.launch {
                FavoriteManager2.toggleFavorite(this@ImageViewerActivity, currentImage.path)
                updateFavoriteButton()
            }
        }
    }

    private fun updateFavoriteButton() {
        val currentImage = images[currentPosition]
        lifecycleScope.launch {
            val isFavorite = FavoriteManager2.isFavorite(this@ImageViewerActivity, currentImage.path)

            if (isFavorite) {
                favoriteButton.setImageResource(android.R.drawable.star_big_on)
                favoriteButton.setColorFilter(ContextCompat.getColor(this@ImageViewerActivity, android.R.color.holo_orange_light))
            } else {
                favoriteButton.setImageResource(android.R.drawable.star_big_off)
                favoriteButton.setColorFilter(ContextCompat.getColor(this@ImageViewerActivity, android.R.color.white))
            }
        }
    }
}