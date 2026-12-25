package com.vknxworks.frigatectrl.data

import okhttp3.Interceptor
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
    if (req.method == "GET" || req.method == "HEAD" || req.url.encodedPath.endsWith("/api/login")) return proceed(req)
    val once = Once(req.body ?: ByteArray(0).toRequestBody())
    return try {
        proceed(req.newBuilder().method(req.method, once).build())
    } catch (e: IOException) {
        if (once.sent) throw NoAnswerException(message())
        throw e
    }
}

/** A success that is a web page. */
internal fun Response.isPage() = isSuccessful && peekBody(512).string().trimStart().startsWith("<")
