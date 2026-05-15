package com.visiontrack.campusconnect.models

data class Company(
    var id: String = "",
    val name: String = "",
    val requiredCgpa: Double = 0.0,
    val lastDate: String = "",
    val numRounds: Int = 0,
    val criteria: String = "",
    var isApplied: Boolean = false,
    val nextRound: String = "",
    val userId: String = ""
)
