package dev.judocards.app.data

import dev.judocards.app.BuildConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Alpha update check against the GitHub releases of this repo.
 *
 * Plain HttpURLConnection on api.github.com — no extra networking stack, and
 * the only traffic the app ever makes. Fails silently when offline: the deck
 * lives on the device, the check is a courtesy.
 */
object UpdateChecker {

    private const val REPO = "CheekyClaps/judo-flashcards"

    // /releases/latest skips prereleases — and every alpha IS a prerelease.
    // The list endpoint returns them newest-first, prereleases included.
    private const val API = "https://api.github.com/repos/$REPO/releases?per_page=1"
    private const val UA = "judo-cards-app"

    data class Latest(
        val tag: String,
        val versionName: String,
        val assetUrl: String,
        val notes: String,
    )

    private val json = Json { ignoreUnknownKeys = true }

    /** The newest published release, or null (offline, no releases, ...). */
    fun latest(): Latest? = runCatching {
        val conn = (URL(API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", UA)
        }
        val body = conn.inputStream.bufferedReader().readText()
        val root = json.parseToJsonElement(body).jsonArray
            .firstOrNull()?.jsonObject
            ?: return@runCatching null
        val tag = root["tag_name"]?.jsonPrimitive?.content ?: return@runCatching null
        val assetUrl = root["assets"]?.jsonArray
            ?.firstNotNullOfOrNull { a ->
                a.jsonObject["browser_download_url"]?.jsonPrimitive?.content
            }
            ?: return@runCatching null
        Latest(
            tag = tag,
            versionName = tag.removePrefix("v"),
            assetUrl = assetUrl,
            notes = root["body"]?.jsonPrimitive?.content.orEmpty(),
        )
    }.getOrNull()

    /** True when [versionName] is newer than the installed one (semver-ish). */
    fun isNewer(versionName: String): Boolean = compare(versionName, BuildConfig.VERSION_NAME) > 0

    private fun compare(a: String, b: String): Int {
        val pa = a.split('.', '-', '+').mapNotNull { it.toIntOrNull() }
        val pb = b.split('.', '-', '+').mapNotNull { it.toIntOrNull() }
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val d = pa.getOrElse(i) { 0 } - pb.getOrElse(i) { 0 }
            if (d != 0) return d
        }
        return 0
    }

    /** Stream the release asset into filesDir/updates/. True on success. */
    fun download(url: String, dest: File): Boolean = runCatching {
        dest.parentFile?.mkdirs()
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 60000
            setRequestProperty("User-Agent", UA)
        }
        conn.inputStream.use { input ->
            FileOutputStream(dest).use { output -> input.copyTo(output) }
        }
        true
    }.getOrDefault(false)
}