package com.example.mymerito.backend.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

internal suspend fun <T> Database.query(block: () -> T): T =
    withContext(Dispatchers.IO) { transaction(this@query) { block() } }
