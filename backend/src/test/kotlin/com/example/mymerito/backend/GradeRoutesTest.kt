package com.example.mymerito.backend

import com.example.mymerito.backend.model.Grade
import com.example.mymerito.backend.model.GradeSummary
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals

private const val VALID = """{"subject":"Sieci komputerowe","grade":3.5,"ects":5,"semester":2}"""

class GradeRoutesTest {

    @Test
    fun `GET zwraca dane startowe`() = apiTest { client ->
        val response = client.get("/api/grades")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(4, response.body<List<Grade>>().size)
    }

    @Test
    fun `GET po id zwraca ocene`() = apiTest { client ->
        val response = client.get("/api/grades/1")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Programowanie w Kotlin", response.body<Grade>().subject)
    }

    @Test
    fun `POST dodaje ocene i zwraca 201`() = apiTest { client ->
        val response = client.post("/api/grades") { jsonBody(VALID) }
        assertEquals(HttpStatusCode.Created, response.status)
        val created = response.body<Grade>()
        assertEquals("Sieci komputerowe", created.subject)
        assertEquals(created, client.get("/api/grades/${created.id}").body<Grade>())
    }

    @Test
    fun `PUT zmienia ocene`() = apiTest { client ->
        val response = client.put("/api/grades/1") { jsonBody(VALID) }
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(Grade(1, "Sieci komputerowe", 3.5, 5, 2), client.get("/api/grades/1").body<Grade>())
    }

    @Test
    fun `DELETE usuwa ocene i zwraca 204`() = apiTest { client ->
        assertEquals(HttpStatusCode.NoContent, client.delete("/api/grades/1").status)
        assertError(HttpStatusCode.NotFound, client.get("/api/grades/1"))
    }

    @Test
    fun `nieistniejace id zwraca 404`() = apiTest { client ->
        assertError(HttpStatusCode.NotFound, client.get("/api/grades/9999"))
        assertError(HttpStatusCode.NotFound, client.put("/api/grades/9999") { jsonBody(VALID) })
        assertError(HttpStatusCode.NotFound, client.delete("/api/grades/9999"))
    }

    @Test
    fun `id abc zwraca 400`() = apiTest { client ->
        assertError(HttpStatusCode.BadRequest, client.get("/api/grades/abc"))
        assertError(HttpStatusCode.BadRequest, client.put("/api/grades/abc") { jsonBody(VALID) })
        assertError(HttpStatusCode.BadRequest, client.delete("/api/grades/abc"))
    }

    @Test
    fun `ocena 7 zwraca 400`() = apiTest { client ->
        val body = VALID.replace("3.5", "7.0")
        assertError(HttpStatusCode.BadRequest, client.post("/api/grades") { jsonBody(body) })
        assertError(HttpStatusCode.BadRequest, client.put("/api/grades/1") { jsonBody(body) })
        assertEquals(4, client.get("/api/grades").body<List<Grade>>().size)
    }

    @Test
    fun `ujemne ECTS zwraca 400`() = apiTest { client ->
        val body = VALID.replace("\"ects\":5", "\"ects\":-3")
        assertError(HttpStatusCode.BadRequest, client.post("/api/grades") { jsonBody(body) })
    }

    @Test
    fun `pusty przedmiot zwraca 400`() = apiTest { client ->
        val body = VALID.replace("Sieci komputerowe", "  ")
        assertError(HttpStatusCode.BadRequest, client.post("/api/grades") { jsonBody(body) })
    }

    @Test
    fun `zepsuty JSON zwraca 400`() = apiTest { client ->
        assertError(HttpStatusCode.BadRequest, client.post("/api/grades") { jsonBody("""{"subject":""") })
    }

    @Test
    fun `summary liczy srednia wazona danych startowych`() = apiTest { client ->
        // (5.0*6 + 4.5*5 + 5.0*4 + 4.0*3) / 18 = 4.69
        assertEquals(GradeSummary(4.69, 18), client.get("/api/grades/summary").body<GradeSummary>())
    }

    @Test
    fun `summary uwzglednia nowa ocene`() = apiTest { client ->
        client.post("/api/grades") { jsonBody("""{"subject":"X","grade":2.0,"ects":12,"semester":1}""") }
        // (84.5 + 2.0*12) / 30 = 3.62
        assertEquals(GradeSummary(3.62, 30), client.get("/api/grades/summary").body<GradeSummary>())
    }

    @Test
    fun `summary dla pustej listy zwraca zera`() = apiTest { client ->
        (1..4).forEach { client.delete("/api/grades/$it") }
        assertEquals(GradeSummary(0.0, 0), client.get("/api/grades/summary").body<GradeSummary>())
    }
}
