package com.vknxworks.frigatectrl.data

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/** A server that ends a connection after half a second without a request, as many do after a few. */
class ClosedConnectionTest {
    private val taken = CopyOnWriteArrayList<String>()

    private fun serve(server: ServerSocket) = thread(isDaemon = true) {
        while (true) {
            val c = runCatching { server.accept() }.getOrNull() ?: break
            c.soTimeout = 500
            thread(isDaemon = true) {
                runCatching {
                    val input = c.getInputStream()
                    while (true) {
                        val head = StringBuilder()
                        while (!head.endsWith("\r\n\r\n")) { val b = input.read(); if (b < 0) return@runCatching; head.append(b.toChar()) }
                        var left = Regex("(?i)content-length: (\\d+)").find(head)?.groupValues?.get(1)?.toInt() ?: 0
                        while (left-- > 0) input.read()
                        taken += head.substring(0, head.indexOf(" HTTP/"))
                        val answer = "{}"
                        c.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${answer.length}\r\n\r\n$answer".toByteArray())
                    }
                }
                runCatching { c.close() }
            }
        }
    }

    @Test fun aChangeAfterAPauseArrivesOnce() = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")).use { server ->
        serve(server)
        val http = OkHttpClient.Builder().addInterceptor(Interceptor { it.proceedOnce(it.request()) { "check first" } }).build()
        fun send(method: String) = http.callFor(Request.Builder().url("http://127.0.0.1:${server.localPort}/a").method(method, if (method == "GET" || method == "DELETE") null else "{}".toRequestBody()).build()).execute().use { it.code }
        for (method in listOf("POST", "PATCH", "DELETE")) {
            send("GET")
            Thread.sleep(1200)
            taken.clear()
            assertEquals(200, send(method))
            assertEquals(listOf("$method /a"), taken)
        }
    }
}
