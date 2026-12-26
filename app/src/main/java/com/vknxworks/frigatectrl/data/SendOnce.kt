package com.vknxworks.frigatectrl.data

import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

/** A change went out, but no answer came: it may have been carried out. */
class NoAnswerException(message: String) : IOException(message)

/**
 * Sends [req]. A change goes out once: OkHttp would repeat it by itself when the connection ends before the answer.
 * Without an answer to a change that went out, it ends in a [NoAnswerException] with [message].
 */
internal fun Interceptor.Chain.proceedOnce(req: Request, message: () -> String): Response {
    if (!req.isChange()) return proceed(req)
    val once = Once(req.body ?: ByteArray(0).toRequestBody())
    return try {
        proceed(req.newBuilder().method(req.method, once).build())
    } catch (e: IOException) {
        if (once.sent) throw NoAnswerException(message())
        throw e
    }
}

/** A change gets a connection of its own ([forChanges]). That is chosen here: an interceptor comes too late for it. */
internal fun OkHttpClient.callFor(req: Request): Call = (if (req.isChange()) forChanges() else this).newCall(req)

/** Everything but reading and signing in. */
private fun Request.isChange() = method != "GET" && method != "HEAD" && !url.encodedPath.endsWith("/api/login")

/**
 * The request for the address [next] a redirect with [code] points to. After a 301, 302 or 303 that is a GET, so a change
 * wouldn't be carried out there although the answer can be "200 OK": null then.
 */
internal fun Request.sentOnTo(next: HttpUrl, code: Int): Request? {
    val b = newBuilder().url(next)
    if (code == 307 || code == 308 || method == "GET" || method == "HEAD") return b.build()
    if (isChange()) return null
    return b.method("GET", null).removeHeader("Content-Type").removeHeader("Content-Length").build()
}

/** A success that is a web page. */
internal fun Response.isPage() = isSuccessful && peekBody(512).string().trimStart().startsWith("<")
