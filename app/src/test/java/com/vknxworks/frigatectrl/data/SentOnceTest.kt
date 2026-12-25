package com.vknxworks.frigatectrl.data

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** A server that takes a change and ends the connection without an answer must have got it once. */
class SentOnceTest {
    @Test fun aChangeGoesOutOnce() {
        val taken = AtomicInteger()
        ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")).use { server ->
            thread(isDaemon = true) {
                while (true) {
                    val c = runCatching { server.accept() }.getOrNull() ?: break
                    thread(isDaemon = true) {
                        runCatching {
                            val r = c.getInputStream().bufferedReader()
                            while (true) {
                                val head = generateSequence { r.readLine()?.ifEmpty { null } }.toList().ifEmpty { break }
                                repeat(head.firstOrNull { it.startsWith("Content-Length: ") }?.substringAfter(": ")?.toInt() ?: 0) { r.read() }
                                if (!head[0].startsWith("GET")) { taken.incrementAndGet(); break }
                                c.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\nok".toByteArray())
                            }
                        }
                        runCatching { c.close() }
                    }
                }
            }
            val http = OkHttpClient.Builder().addInterceptor(Interceptor { it.proceedOnce(it.request()) { "check first" } }).build()
            val url = "http://127.0.0.1:${server.localPort}/api/export/1"
            fun get() = http.newCall(Request.Builder().url(url).build()).execute()
            for (method in listOf("POST", "PATCH", "DELETE")) {
                // Several connections that are kept open: OkHttp would go through them one after the other.
                List(3) { get() }.forEach { assertEquals("ok", it.body!!.string()) }
                val e = runCatching { http.newCall(Request.Builder().url(url).method(method, if (method == "DELETE") null else "{}".toRequestBody()).build()).execute() }.exceptionOrNull()
                assertTrue("$method: $e", e is NoAnswerException)
                assertEquals(method, 1, taken.getAndSet(0))
            }
        }
    }
}
