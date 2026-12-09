package za.org.aurorah.hub.data

import com.google.gson.JsonParser

/** Error that carries a message that is safe to show to the user (taken from the API's {"error": "..."} body). */
class ApiException(message: String) : Exception(message)

/** Extracts the friendly message from an API error body; falls back to a generic message. Pure, so it is unit tested. */
fun parseApiError(body: String?): String {
    val generic = "Something went wrong. Please try again."
    if (body.isNullOrBlank()) return generic
    return try {
        JsonParser.parseString(body).asJsonObject["error"]?.asString ?: generic
    } catch (e: Exception) {
        generic
    }
}
