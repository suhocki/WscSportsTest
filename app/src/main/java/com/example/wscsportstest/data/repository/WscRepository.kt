package com.example.wscsportstest.data.repository

import com.example.wscsportstest.data.model.Response
import com.example.wscsportstest.data.remote.WscApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WscRepository @Inject constructor(
    private val api: WscApi
) {
    suspend fun getGames(): List<Response> {
        return try {
            val root = api.getGames()
            root.response.filter { 
                it.wscGame?.primeStory != null && it.wscGame.primeStory.pages?.isNotEmpty() == true
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
