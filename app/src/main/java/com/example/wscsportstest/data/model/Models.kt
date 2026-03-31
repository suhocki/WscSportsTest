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
    val score: Score?,
    val teams: Teams?,
    val goals: Goals?,
    val league: League?,
    val fixture: Fixture?,
    val wscGame: WscGame?,
    val storifyMeHandle: String?,
    @JsonProperty("storifyMeID")
    val storifyMeId: Long?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Score(
    val fulltime: Fulltime?,
    val halftime: Halftime?,
    val extratime: Extratime?,
    val penalty: Penalty?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Fulltime(
    val home: Any?,
    val away: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Halftime(
    val home: Any?,
    val away: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Extratime(
    val away: Any?,
    val home: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Penalty(
    val home: Any?,
    val away: Any?,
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
    val id: Long?,
    val winner: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Home(
    val name: String?,
    val id: Long?,
    val logo: String?,
    val winner: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Goals(
    val away: Any?,
    val home: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class League(
    val logo: String?,
    val season: Long?,
    val country: String?,
    val round: String?,
    val id: Long?,
    val flag: String?,
    val name: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Fixture(
    val timezone: String?,
    val periods: Periods?,
    val timestamp: Long?,
    val status: Status?,
    val date: String?,
    val venue: Venue?,
    val id: Long?,
    val referee: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Periods(
    val second: Any?,
    val first: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Status(
    val long: String?,
    val short: String?,
    val elapsed: Any?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Venue(
    val name: String?,
    val id: Long?,
    val city: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class WscGame(
    val primeStory: PrimeStory?,
    val gameId: String?,
    val name: String?,
    val gameTime: String?,
    val homeTeamName: String?,
    val awayTeamName: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class PrimeStory(
    val pages: List<Page>?,
    val title: String?,
    val storyId: String?,
    val storyThumbnail: String?,
    val publishDate: String?,
    val storyThumbnailSquare: String?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Page(
    val rating: Long?,
    val eventType: String?,
    val homeScore: Long?,
    val actionType: String?,
    @JsonProperty("paggeId")
    val pageId: String?,
    val duration: Long?,
    val period: String?,
    val videoUrl: String?,
    val gameClock: String?,
    val title: String?,
    val awayScore: Long?,
)
