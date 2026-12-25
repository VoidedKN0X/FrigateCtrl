package com.vknxworks.frigatectrl.data

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Test

/** Where a redirect leads: a change never becomes a reading, whose "ok" would count as done. */
class RedirectedTest {
    private fun to(method: String, path: String, code: Int): String? {
        val body = if (method == "GET" || method == "HEAD") null else "{}".toRequestBody()
        return Request.Builder().url("https://frigate.example.org$path").method(method, body).build()
            .sentOnTo("https://frigate.example.org/other".toHttpUrl(), code)?.let { "${it.method} ${it.url.encodedPath} ${it.body != null}" }
    }

    @Test fun aChangeNeverBecomesAReading() {
        for (code in listOf(301, 302, 303)) {
            for (method in listOf("POST", "PUT", "PATCH", "DELETE")) assertEquals("$code $method", null, to(method, "/api/export/1", code))
            assertEquals("GET /other false", to("GET", "/api/events", code))
            // Signing in changes nothing, and its session can come with the redirect.
            assertEquals("GET /other false", to("POST", "/api/login", code))
        }
        for (code in listOf(307, 308)) assertEquals("DELETE /other true", to("DELETE", "/api/export/1", code))
    }
}
