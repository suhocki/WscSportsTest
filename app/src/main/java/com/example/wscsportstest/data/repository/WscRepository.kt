package com.example.wscsportstest.data.repository

import com.example.wscsportstest.data.remote.WscApiService
import com.example.wscsportstest.domain.model.Match
import com.example.wscsportstest.domain.model.MatchPage
import javax.inject.Inject
import javax.inject.Singleton

interface WscRepository {
    suspend fun getMatchesGroupedByLeague(): Map<String, List<Match>>
}

@Singleton
class WscRepositoryImpl @Inject constructor(
    private val apiService: WscApiService
) : WscRepository {

    override suspend fun getMatchesGroupedByLeague(): Map<String, List<Match>> {
        val root = apiService.getGames()
        return root.response
            .filter { it.wscGame?.primeStory?.pages != null && it.wscGame.primeStory.pages.isNotEmpty() }
            .map { response ->
                val pages = response.wscGame!!.primeStory!!.pages!!.map { page ->
                    MatchPage(
                        videoUrl = page.videoUrl ?: "",
                        title = page.title ?: "",
                        duration = page.duration ?: 0L,
                        homeScore = page.homeScore ?: 0L,
                        awayScore = page.awayScore ?: 0L
                    )
                }
                val lastPage = pages.last()
                Match(
                    id = response.wscGame.gameId ?: response.wscgameId ?: "",
                    homeTeamName = response.teams?.home?.name ?: "",
                    awayTeamName = response.teams?.away?.name ?: "",
                    homeTeamLogo = response.teams?.home?.logo ?: "",
                    awayTeamLogo = response.teams?.away?.logo ?: "",
                    homeScore = lastPage.homeScore,
                    awayScore = lastPage.awayScore,
                    leagueName = response.league?.name ?: "Unknown League",
                    leagueLogo = response.league?.logo ?: "",
                    pages = pages
                )
            }
            .groupBy { it.leagueName }
    }
}
