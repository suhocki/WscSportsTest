package com.example.wscsportstest.data.remote

import com.example.wscsportstest.data.model.Root
import retrofit2.http.GET

interface WscApiService {
    @GET("tests/mobile-task/games.json")
    suspend fun getGames(): Root

    companion object {
        const val BASE_URL = "https://growthprodeus2.prod-cdn.clipro.tv/"
    }
}
