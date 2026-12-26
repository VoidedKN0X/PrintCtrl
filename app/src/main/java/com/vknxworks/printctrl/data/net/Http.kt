package com.vknxworks.printctrl.data.net

import com.vknxworks.printctrl.R
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody
import okio.Buffer
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Bambuddy and Spoolman both change often, so every model is parsed leniently: unknown fields are
 * ignored, a null or wrong-typed value falls back to the field's default, and fields are snake_case
 * on the wire.
 */
val ApiJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
    namingStrategy = JsonNamingStrategy.SnakeCase
}

/** A request the server answered with an error status. [detail] is the server's own message, if any. */
class ApiException(val code: Int, val detail: String?) : IOException(detail ?: "HTTP $code")

/** The server answered, but not with what a Bambuddy ([spoolman] false) or Spoolman server would send. */
class NotThisServerException(val spoolman: Boolean) :
    IOException(if (spoolman) "Not a Spoolman server" else "Not a Bambuddy server")

/** Runs the call on OkHttp's thread pool and cancels it when the coroutine is cancelled. */
suspend fun Call.await(): Response = suspendCancellableCoroutine { cont ->
    cont.invokeOnCancellation { runCatching { cancel() } }
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (!cont.isCompleted) cont.resumeWithException(e)
        }

        override fun onResponse(call: Call, response: Response) {
            cont.resume(response)
        }
    })
}

/** Most a JSON answer from Bambuddy or Spoolman may be; real ones are far smaller. */
const val MAX_JSON_BYTES = 32L * 1024 * 1024

/** Most a camera picture or cover image may be. */
const val MAX_IMAGE_BYTES = 32L * 1024 * 1024

/**
 * Reads at most [max] bytes of a response body. A bigger answer is refused instead of filling the phone's
 * memory, so a broken or hostile server can't crash the app.
 */
fun ResponseBody.bytesAtMost(max: Long): ByteArray {
    if (contentLength() > max) throw UserMessageException(R.string.err_answer_too_large)
    val source = source()
    val buffer = Buffer()
    while (buffer.size <= max) {
        if (source.read(buffer, 64L * 1024) == -1L) break
    }
    if (buffer.size > max) throw UserMessageException(R.string.err_answer_too_large)
    return buffer.readByteArray()
}

/** [bytesAtMost] as text, in the charset the server names (UTF-8 when it names none). */
fun ResponseBody.textAtMost(max: Long = MAX_JSON_BYTES): String =
    String(bytesAtMost(max), contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8)

/**
 * Runs the call and hands the response to [read] on OkHttp's own thread, then closes it. The body is read from
 * the network there: reading it after [await] would happen on the caller's thread, which is the main thread for
 * calls started from a screen (Android refuses network reads there, and a slow answer would freeze the app).
 */
suspend fun <T> Call.awaitRead(read: (Response) -> T): T = suspendCancellableCoroutine { cont ->
    cont.invokeOnCancellation { runCatching { cancel() } }
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (!cont.isCompleted) cont.resumeWithException(e)
        }

        override fun onResponse(call: Call, response: Response) {
            val result = runCatching { response.use(read) }
            if (!cont.isCompleted) cont.resumeWith(result)
        }
    })
}

/**
 * Sends [request] and returns the body as text, or throws [ApiException] for an error status. Unless it only [reads]
 * it goes out [Once], and when no answer comes after that, the message says it isn't known whether it was carried out.
 */
suspend fun OkHttpClient.text(request: Request, reads: Boolean = request.method == "GET"): String {
    val once = if (reads) null else Once(request.body ?: ByteArray(0).toRequestBody())
    val out = if (once == null) request else request.newBuilder().method(request.method, once).build()
    return try {
        (if (once != null) forChanges() else this).newCall(out).awaitRead { r ->
            if (once != null && turnedIntoARead(r, request.method)) throw UserMessageException(R.string.error_change_redirected, r.request.url.host)
            val body = r.body?.textAtMost().orEmpty()
            if (!r.isSuccessful) throw ApiException(r.code, errorDetail(body))
            // A page from something in between (a proxy's sign-in) isn't the server's answer, also with "200 OK".
            if (once != null && body.trimStart().startsWith("<")) throw UserMessageException(R.string.err_page_answered)
            body
        }
    } catch (e: IOException) {
        if (once?.sent == true && e !is ApiException && e !is UserMessageException) throw UserMessageException(R.string.err_no_answer)
        throw e
    }
}

/** Bambuddy answers errors with {"detail": ...}, Spoolman with {"message": ...}. */
private fun errorDetail(body: String): String? {
    return runCatching {
        val obj = ApiJson.parseToJsonElement(body) as? JsonObject ?: return null
        listOf("detail", "message").firstNotNullOfOrNull { key -> (obj[key] as? JsonPrimitive)?.contentOrNull }
    }.getOrNull()?.take(300)
}

/**
 * [base] plus a path below it, keeping any path prefix the server lives under. A trailing slash is
 * kept: Bambuddy registers list routes as e.g. "/printers/", and its web-app catch-all answers the
 * address without the slash with 404 instead of redirecting.
 */
fun HttpUrl.below(path: String): HttpUrl.Builder = newBuilder().apply {
    path.trim('/').split('/').filter { it.isNotEmpty() }.forEach { addPathSegment(it) }
    if (path.endsWith("/")) addPathSegment("")
}

/** "host:port" for pinning and for matching requests to a server. */
fun HttpUrl.origin(): String = "${host.lowercase()}:$port"
