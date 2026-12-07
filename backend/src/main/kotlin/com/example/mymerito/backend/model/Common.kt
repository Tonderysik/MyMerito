package com.example.mymerito.backend.model

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(val error: String, val status: Int)

@Serializable
data class HealthResponse(val status: String)

const val MAX_TEXT_LENGTH = 200

internal fun requireText(value: String, field: String) {
    require(value.isNotBlank()) { "Pole $field nie może być puste" }
    require(value.length <= MAX_TEXT_LENGTH) {
        "Pole $field może mieć najwyżej $MAX_TEXT_LENGTH znaków"
    }
}
