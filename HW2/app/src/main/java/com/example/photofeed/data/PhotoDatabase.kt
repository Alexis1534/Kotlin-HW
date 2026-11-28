package com.example.photofeed.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction

@Entity(tableName = "photos")
data class Photo(
    @PrimaryKey val position: Int,
    val pageNumber: Int,
    val author: String,
    val width: Int,
    val height: Int,
    val imageUrl: String,
)

@Entity(tableName = "photo_pages")
data class CachedPage(
    @PrimaryKey val pageNumber: Int,
    val nextPage: Int?,
)

data class PhotoPage(val photos: List<Photo>, val nextPage: Int?)

@Dao
abstract class PhotoDao {
    // восстанавливаем тот же порядок карточек, что и был в ленте
    @Query("SELECT * FROM photos ORDER BY position")
    abstract fun readPhotos(): List<Photo>

    @Query("SELECT * FROM photo_pages ORDER BY pageNumber DESC LIMIT 1")
    abstract fun readLastPage(): CachedPage?

    @Query("DELETE FROM photos WHERE pageNumber = :pageNumber")
    abstract fun deletePagePhotos(pageNumber: Int)

    @Insert
    abstract fun insertPhotos(photos: List<Photo>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertPage(page: CachedPage)

    @Transaction
    open fun readFeed(): PhotoPage? {
        val lastPage = readLastPage() ?: return null
        return PhotoPage(readPhotos(), lastPage.nextPage)
    }

    // карточки и номер след страницы сохраняем вместе
    @Transaction
    open fun savePage(pageNumber: Int, result: PhotoPage) {
        deletePagePhotos(pageNumber)
        insertPhotos(result.photos)
        insertPage(CachedPage(pageNumber, result.nextPage))
    }
}

@Database(entities = [Photo::class, CachedPage::class], version = 1)
abstract class PhotoDatabase : RoomDatabase() {
    abstract fun photos(): PhotoDao
}
