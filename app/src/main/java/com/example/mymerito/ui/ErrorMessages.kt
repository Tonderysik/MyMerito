package com.example.mymerito.ui

import com.example.mymerito.data.remote.ApiClient
import com.example.mymerito.data.remote.ErrorDto
import java.io.IOException
import retrofit2.HttpException

/** Zamienia wyjątek na komunikat dla użytkownika. */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> serverMessage() ?: "Błąd serwera (kod ${code()})"
    is IOException -> "Brak połączenia z serwerem. Sprawdź, czy backend działa i aplikacja ma dostęp do sieci lokalnej."
    else -> "Wystąpił nieoczekiwany błąd"
}

private fun HttpException.serverMessage(): String? = try {
    response()?.errorBody()?.string()?.let { ApiClient.json.decodeFromString<ErrorDto>(it).error }
} catch (e: Exception) {
    null
}
