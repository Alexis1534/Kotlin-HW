package com.example.photofeed.data

import android.database.sqlite.SQLiteException
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import java.io.IOException
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl

enum class GalleryError {
    NETWORK, SERVER, INVALID_RESPONSE, STORAGE
}

class PhotoLoadException(val reason: GalleryError) : Exception()

class PhotoRepository(
    private val api: PhotoApi,
    private val baseUrl: HttpUrl,
    private val dao: PhotoDao,
    private val pageSize: Int,
    private val thumbnailMaxSide: Int,
) {
    suspend fun readCache(): PhotoPage? = withContext(Dispatchers.IO) {
        readOrWriteCache { dao.readFeed() }
    }

    suspend fun loadPage(pageNumber: Int, previousCount: Int): PhotoPage =
        withContext(Dispatchers.IO) {
            val response = try {
                api.getPhotos(pageNumber, pageSize)
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: JsonParseException) {
                throw PhotoLoadException(GalleryError.INVALID_RESPONSE)
            } catch (_: MalformedJsonException) {
                throw PhotoLoadException(GalleryError.INVALID_RESPONSE)
            } catch (_: IllegalStateException) {
                throw PhotoLoadException(GalleryError.INVALID_RESPONSE)
            } catch (_: IOException) {
                throw PhotoLoadException(GalleryError.NETWORK)
            }
            if (!response.isSuccessful) throw PhotoLoadException(GalleryError.SERVER)

            val body = response.body() ?: throw PhotoLoadException(GalleryError.INVALID_RESPONSE)

            // продолжаем нумерацию с конца загруженного списка
            val photos = body.mapIndexed { index, item ->
                toPhoto(item, pageNumber, previousCount + index + 1)
            }
            if (pageNumber == FIRST_PAGE && photos.isEmpty()) {
                throw PhotoLoadException(GalleryError.INVALID_RESPONSE)
            }

            val hasNextPage = response.headers().values("Link").any { NEXT_LINK.containsMatchIn(it) }
            val nextPage = if (photos.isNotEmpty() && hasNextPage) pageNumber + 1 else null
            val result = PhotoPage(photos, nextPage)
            readOrWriteCache { dao.savePage(pageNumber, result) }
            result
        }

    private fun toPhoto(item: RemotePhoto?, page: Int, position: Int): Photo {
        val id = item?.id?.takeIf { it.isNotBlank() }
        val author = item?.author?.takeIf { it.isNotBlank() }
        val width = item?.width?.takeIf { it > 0 }
        val height = item?.height?.takeIf { it > 0 }
        if (id == null || author == null || width == null || height == null) {
            throw PhotoLoadException(GalleryError.INVALID_RESPONSE)
        }

        // уменьшаем обе стороны в одинак пропорции
        val scale = (thumbnailMaxSide.toDouble() / maxOf(width, height)).coerceAtMost(1.0)
        val thumbnailWidth = (width * scale).roundToInt().coerceAtLeast(1)
        val thumbnailHeight = (height * scale).roundToInt().coerceAtLeast(1)
        val url = baseUrl.newBuilder()
            .addPathSegment("id")
            .addPathSegment(id)
            .addPathSegment(thumbnailWidth.toString())
            .addPathSegment(thumbnailHeight.toString())
            .build()
        return Photo(position, page, author, width, height, url.toString())
    }

    private inline fun <T> readOrWriteCache(operation: () -> T): T {
        try {
            return operation()
        } catch (_: SQLiteException) {
            throw PhotoLoadException(GalleryError.STORAGE)
        }
    }

    companion object {
        const val FIRST_PAGE = 1
        private val NEXT_LINK = Regex(""";\s*rel\s*=\s*"?next"?\s*(?:,|;|$)""")
    }
}
