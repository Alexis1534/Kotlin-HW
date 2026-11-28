package com.example.photofeed

import android.app.Application
import androidx.room.Room
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import com.example.photofeed.data.PhotoApi
import com.example.photofeed.data.PhotoDatabase
import com.example.photofeed.data.PhotoRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GalleryApplication : Application(), ImageLoaderFactory {
    val repository: PhotoRepository by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(getString(R.string.photos_api_base_url))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val database = Room.databaseBuilder(this, PhotoDatabase::class.java, DATABASE_NAME).build()
        PhotoRepository(
            api = retrofit.create(PhotoApi::class.java),
            baseUrl = retrofit.baseUrl(),
            dao = database.photos(),
            pageSize = resources.getInteger(R.integer.page_size),
            thumbnailMaxSide = resources.getInteger(R.integer.thumbnail_max_side),
        )
    }

    // кэш на диске, чтобы уже открытые фото были доступны офлайн в тч
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .respectCacheHeaders(false)
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve(IMAGE_CACHE_DIRECTORY))
                .maxSizeBytes(resources.getInteger(R.integer.image_cache_bytes).toLong())
                .build()
        }
        .build()

    private companion object {
        const val DATABASE_NAME = "photo-feed.db"
        const val IMAGE_CACHE_DIRECTORY = "photos"
    }
}
