package com.example.wscsportstest.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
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
) : Parcelable

@Parcelize
data class MatchPage(
    val videoUrl: String,
    val title: String,
    val duration: Long,
    val homeScore: Long,
    val awayScore: Long
) : Parcelable
