package com.example.mymerito.backend.routes

import com.example.mymerito.backend.model.ScheduleItemRequest
import com.example.mymerito.backend.repository.ScheduleRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.scheduleRoutes(repository: ScheduleRepository) {
    route("/schedule") {
        get { call.respond(repository.all()) }

        get("/{id}") {
            val id = call.idParameter()
            call.respond(repository.find(id) ?: throw notFound(id))
        }

        post {
            val request = call.receive<ScheduleItemRequest>().also { it.validate() }
            call.respond(HttpStatusCode.Created, repository.add(request))
        }

        put("/{id}") {
            val id = call.idParameter()
            val request = call.receive<ScheduleItemRequest>().also { it.validate() }
            call.respond(repository.update(id, request) ?: throw notFound(id))
        }

        delete("/{id}") {
            val id = call.idParameter()
            if (!repository.delete(id)) throw notFound(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private fun notFound(id: Int) = NotFoundException("Nie znaleziono zajęć o id $id")
