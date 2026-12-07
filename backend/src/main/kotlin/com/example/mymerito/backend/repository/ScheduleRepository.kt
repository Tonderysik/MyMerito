package com.example.mymerito.backend.repository

import com.example.mymerito.backend.db.ScheduleItems
import com.example.mymerito.backend.model.ScheduleItem
import com.example.mymerito.backend.model.ScheduleItemRequest
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

class ScheduleRepository(private val database: Database) {

    suspend fun all(): List<ScheduleItem> = database.query {
        ScheduleItems.selectAll()
            .orderBy(ScheduleItems.date to SortOrder.ASC, ScheduleItems.startTime to SortOrder.ASC)
            .map { it.toItem() }
    }

    suspend fun find(id: Int): ScheduleItem? = database.query {
        ScheduleItems.selectAll().where { ScheduleItems.id eq id }.singleOrNull()?.toItem()
    }

    suspend fun add(request: ScheduleItemRequest): ScheduleItem = database.query {
        val id = ScheduleItems.insertAndGetId { it.fill(request) }.value
        request.toItem(id)
    }

    suspend fun update(id: Int, request: ScheduleItemRequest): ScheduleItem? = database.query {
        val updated = ScheduleItems.update({ ScheduleItems.id eq id }) { it.fill(request) }
        if (updated == 0) null else request.toItem(id)
    }

    suspend fun delete(id: Int): Boolean = database.query {
        ScheduleItems.deleteWhere { ScheduleItems.id eq id } > 0
    }

    private fun UpdateBuilder<*>.fill(request: ScheduleItemRequest) {
        this[ScheduleItems.startTime] = request.startTime
        this[ScheduleItems.endTime] = request.endTime
        this[ScheduleItems.title] = request.title
        this[ScheduleItems.room] = request.room
        this[ScheduleItems.lecturer] = request.lecturer
        this[ScheduleItems.date] = request.date
    }

    private fun ScheduleItemRequest.toItem(id: Int) =
        ScheduleItem(id, startTime, endTime, title, room, lecturer, date)

    private fun ResultRow.toItem() = ScheduleItem(
        id = this[ScheduleItems.id].value,
        startTime = this[ScheduleItems.startTime],
        endTime = this[ScheduleItems.endTime],
        title = this[ScheduleItems.title],
        room = this[ScheduleItems.room],
        lecturer = this[ScheduleItems.lecturer],
        date = this[ScheduleItems.date]
    )
}
