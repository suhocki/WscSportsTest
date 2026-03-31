package com.example.wscsportstest.data.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class Root(
    val response: List<Response>,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Response(
    @JsonProperty("WSCGameId")
    val wscgameId: String?,
    val teams: Teams?,
    val league: League?,
    val wscGame: WscGame?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Teams(
    val away: Away?,
    val home: Home?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Away(
    val name: String?,
    val logo: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Home(
    val name: String?,
    val logo: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class League(
    val logo: String?,
    val name: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class WscGame(
    val primeStory: PrimeStory?,
    val gameId: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class PrimeStory(
    val pages: List<Page>?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Page(
    val homeScore: Long?,
    val duration: Long?,
    val videoUrl: String?,
    val title: String?,
    val awayScore: Long?,
)
