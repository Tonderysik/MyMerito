package com.example.mymerito.backend

import com.example.mymerito.backend.db.DatabaseFactory
import com.example.mymerito.backend.plugins.configureCallLogging
import com.example.mymerito.backend.plugins.configureSerialization
import com.example.mymerito.backend.plugins.configureStatusPages
import com.example.mymerito.backend.repository.GradeRepository
import com.example.mymerito.backend.repository.ScheduleRepository
import com.example.mymerito.backend.routes.configureRouting
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.jetbrains.exposed.v1.jdbc.Database

fun main() {
    val database = DatabaseFactory.init("jdbc:h2:file:./data/mymerito")
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") { module(database) }.start(wait = true)
}

fun Application.module(database: Database) {
    configureCallLogging()
    configureSerialization()
    configureStatusPages()
    configureRouting(GradeRepository(database), ScheduleRepository(database))
}
