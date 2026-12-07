package com.example.mymerito.backend.db

import org.jetbrains.exposed.v1.jdbc.insert

/** Dane startowe przeniesione z ekranów aplikacji. */
object SeedData {
    fun insert() {
        grade("Programowanie w Kotlin", 5.0, 6)
        grade("Architektura Systemów", 4.5, 5)
        grade("Projektowanie Interfejsów UI/UX", 5.0, 4)
        grade("Język Angielski w IT", 4.0, 3)

        lesson("08:15", "11:30", "Programowanie Urządzeń Mobilnych", "Sala 204A", "dr inż. Kowalski")
        lesson("11:45", "15:00", "Bazy Danych i Architektury Chmurowe", "Lab 12", "mgr Nowak")
        lesson("15:15", "18:30", "Zarządzanie Projektami IT", "Sala Wykładowa 1", "dr Wiśniewski")
    }

    private fun grade(subject: String, value: Double, ects: Int) {
        Grades.insert {
            it[Grades.subject] = subject
            it[grade] = value
            it[Grades.ects] = ects
            it[semester] = 1
        }
    }

    private fun lesson(start: String, end: String, title: String, room: String, lecturer: String) {
        ScheduleItems.insert {
            it[startTime] = start
            it[endTime] = end
            it[ScheduleItems.title] = title
            it[ScheduleItems.room] = room
            it[ScheduleItems.lecturer] = lecturer
            it[date] = "2026-12-12"
        }
    }
}
