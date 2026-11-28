package com.example.photofeed.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PhotoApi {
    // берем весь ответ, чтобы прочитать заголовок Link
    @GET("v2/list")
    suspend fun getPhotos(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<List<RemotePhoto?>>
}

data class RemotePhoto(
    val id: String?,
    val author: String?,
    val width: Int?,
    val height: Int?,
)
