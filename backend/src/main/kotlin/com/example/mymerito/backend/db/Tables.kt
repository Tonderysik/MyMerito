package com.example.mymerito.backend.db

import com.example.mymerito.backend.model.MAX_TEXT_LENGTH
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object Grades : IntIdTable("grades") {
    val subject = varchar("subject", MAX_TEXT_LENGTH)
    val grade = double("grade")
    val ects = integer("ects")
    val semester = integer("semester")
}

object ScheduleItems : IntIdTable("schedule_items") {
    val startTime = varchar("start_time", 5)
    val endTime = varchar("end_time", 5)
    val title = varchar("title", MAX_TEXT_LENGTH)
    val room = varchar("room", MAX_TEXT_LENGTH)
    val lecturer = varchar("lecturer", MAX_TEXT_LENGTH)
    val date = varchar("date", 10)
}
