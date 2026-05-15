package com.visiontrack.campusconnect.models

data class Timetable(
    var id: String = "",
    val type: String = "", // "Class" or "Exam"
    val title: String = "",
    val time: String = "",
    val dayOrDate: String = "",
    val userId: String = ""
)
