package com.example.mymerito.backend.model

import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.serialization.Serializable

private val TIME = Regex("([01]\\d|2[0-3]):[0-5]\\d")
private val DATE = Regex("\\d{4}-\\d{2}-\\d{2}")

@Serializable
data class ScheduleItem(
    val id: Int,
    val startTime: String,
    val endTime: String,
    val title: String,
    val room: String,
    val lecturer: String,
    val date: String
)

/** Dane przesyłane przy dodawaniu i edycji zajęć. */
@Serializable
data class ScheduleItemRequest(
    val startTime: String,
    val endTime: String,
    val title: String,
    val room: String,
    val lecturer: String,
    val date: String
) {
    fun validate() {
        require(TIME.matches(startTime)) { "startTime musi mieć format HH:mm" }
        require(TIME.matches(endTime)) { "endTime musi mieć format HH:mm" }
        require(startTime < endTime) { "startTime musi być wcześniejsza niż endTime" }
        requireText(title, "title")
        requireText(room, "room")
        requireText(lecturer, "lecturer")
        require(isDate(date)) { "date musi być poprawną datą w formacie yyyy-MM-dd" }
    }

    private fun isDate(value: String): Boolean {
        if (!DATE.matches(value)) return false
        return try {
            LocalDate.parse(value)
            true
        } catch (e: DateTimeParseException) {
            false
        }
    }
}
