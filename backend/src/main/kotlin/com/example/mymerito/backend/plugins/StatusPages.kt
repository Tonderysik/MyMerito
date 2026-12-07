package com.example.mymerito.backend.plugins

import com.example.mymerito.backend.model.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<NotFoundException> { call, cause ->
            call.respondError(HttpStatusCode.NotFound, cause.message ?: "Nie znaleziono")
        }
        exception<BadRequestException> { call, cause ->
            // Ktor opakowuje błędy parsowania JSON w BadRequestException z przyczyną
            val message = if (cause.cause != null) "Błędny format JSON lub brak wymaganego pola"
            else cause.message ?: "Nieprawidłowe żądanie"
            call.respondError(HttpStatusCode.BadRequest, message)
        }
        // Brak lub zły nagłówek Content-Type
        exception<ContentTransformationException> { call, _ ->
            call.respondError(HttpStatusCode.BadRequest, "Wymagane dane JSON z nagłówkiem Content-Type: application/json")
        }
        // Wyjątki z require() w walidacji modeli
        exception<IllegalArgumentException> { call, cause ->
            call.respondError(HttpStatusCode.BadRequest, cause.message ?: "Nieprawidłowe dane")
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Nieoczekiwany błąd", cause)
            call.respondError(HttpStatusCode.InternalServerError, "Wewnętrzny błąd serwera")
        }
        unhandled { call ->
            call.respondError(HttpStatusCode.NotFound, "Nie znaleziono zasobu")
        }
    }
}

private suspend fun ApplicationCall.respondError(status: HttpStatusCode, message: String) {
    respond(status, ErrorResponse(message, status.value))
}
