package com.example.mymerito.backend.routes

import com.example.mymerito.backend.model.HealthResponse
import com.example.mymerito.backend.repository.GradeRepository
import com.example.mymerito.backend.repository.ScheduleRepository
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.configureRouting(grades: GradeRepository, schedule: ScheduleRepository) {
    routing {
        route("/api") {
            get("/health") { call.respond(HealthResponse("UP")) }
            gradeRoutes(grades)
            scheduleRoutes(schedule)
        }
    }
}

internal fun ApplicationCall.idParameter(): Int =
    parameters["id"]?.toIntOrNull()
        ?: throw BadRequestException("Nieprawidłowe id – wymagana liczba całkowita")
