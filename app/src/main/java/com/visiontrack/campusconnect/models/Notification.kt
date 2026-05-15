package com.visiontrack.campusconnect.models

data class Notification(
    val title: String = "",
    val message: String = "",
    val type: String = "" // "Assignment" or "Placement"
)
