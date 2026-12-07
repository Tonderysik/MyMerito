package com.example.mymerito.backend.db

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.exists
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseFactory {
    fun init(url: String): Database {
        val database = Database.connect(url, driver = "org.h2.Driver")
        transaction(database) {
            // Dane startowe tylko przy tworzeniu bazy – usunięte rekordy nie wracają po restarcie
            val firstStart = !Grades.exists()
            SchemaUtils.create(Grades, ScheduleItems)
            if (firstStart) SeedData.insert()
        }
        return database
    }
}
