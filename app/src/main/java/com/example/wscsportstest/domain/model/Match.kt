package com.example.wscsportstest.domain.model

data class Match(
    val id: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val homeTeamLogo: String,
    val awayTeamLogo: String,
    val homeScore: Long,
    val awayScore: Long,
    val leagueName: String,
    val leagueLogo: String,
    val pages: List<MatchPage>
)

data class MatchPage(
    val videoUrl: String,
    val title: String,
    val duration: Long,
    val homeScore: Long,
    val awayScore: Long
)
