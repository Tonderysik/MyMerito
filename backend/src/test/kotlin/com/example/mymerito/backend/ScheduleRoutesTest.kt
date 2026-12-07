package com.example.mymerito.backend

import com.example.mymerito.backend.model.HealthResponse
import com.example.mymerito.backend.model.ScheduleItem
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals

private const val VALID =
    """{"startTime":"09:00","endTime":"10:30","title":"Seminarium","room":"101","lecturer":"dr Z","date":"2026-12-13"}"""

class ScheduleRoutesTest {

    @Test
    fun `health zwraca UP`() = apiTest { client ->
        assertEquals(HealthResponse("UP"), client.get("/api/health").body<HealthResponse>())
    }

    @Test
    fun `GET zwraca plan i pojedyncze zajecia`() = apiTest { client ->
        assertEquals(3, client.get("/api/schedule").body<List<ScheduleItem>>().size)
        assertEquals("08:15", client.get("/api/schedule/1").body<ScheduleItem>().startTime)
    }

    @Test
    fun `POST PUT DELETE dzialaja poprawnie`() = apiTest { client ->
        val response = client.post("/api/schedule") { jsonBody(VALID) }
        assertEquals(HttpStatusCode.Created, response.status)
        val id = response.body<ScheduleItem>().id

        val updated = client.put("/api/schedule/$id") { jsonBody(VALID.replace("101", "102")) }
        assertEquals(HttpStatusCode.OK, updated.status)
        assertEquals("102", client.get("/api/schedule/$id").body<ScheduleItem>().room)

        assertEquals(HttpStatusCode.NoContent, client.delete("/api/schedule/$id").status)
        assertError(HttpStatusCode.NotFound, client.get("/api/schedule/$id"))
    }

    @Test
    fun `bledne id zwraca 404 lub 400`() = apiTest { client ->
        assertError(HttpStatusCode.NotFound, client.get("/api/schedule/9999"))
        assertError(HttpStatusCode.BadRequest, client.get("/api/schedule/abc"))
    }

    @Test
    fun `bledne dane zajec zwracaja 400`() = apiTest { client ->
        val invalid = listOf(
            VALID.replace("09:00", "9.00"),
            VALID.replace("10:30", "25:00"),
            VALID.replace("10:30", "08:00"),
            VALID.replace("2026-12-13", "2026-02-30"),
            VALID.replace("Seminarium", ""),
            "{zepsuty"
        )
        invalid.forEach { body ->
            assertError(HttpStatusCode.BadRequest, client.post("/api/schedule") { jsonBody(body) })
        }
    }
}
