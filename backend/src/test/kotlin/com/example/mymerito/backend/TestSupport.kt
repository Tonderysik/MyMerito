package com.example.mymerito.backend

import com.example.mymerito.backend.db.DatabaseFactory
import com.example.mymerito.backend.model.ErrorResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import java.util.UUID
import kotlin.test.assertEquals

/** Uruchamia aplikację testową na osobnej, pustej bazie H2 w pamięci (z danymi startowymi). */
fun apiTest(block: suspend (HttpClient) -> Unit) = testApplication {
    val database = DatabaseFactory.init("jdbc:h2:mem:test-${UUID.randomUUID()};DB_CLOSE_DELAY=-1")
    application { module(database) }
    block(createClient { install(ContentNegotiation) { json() } })
}

fun HttpRequestBuilder.jsonBody(json: String) {
    contentType(ContentType.Application.Json)
    setBody(json)
}

suspend fun assertError(expected: HttpStatusCode, response: HttpResponse) {
    assertEquals(expected, response.status)
    assertEquals(expected.value, response.body<ErrorResponse>().status)
}
