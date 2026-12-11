package dev.judocards.app

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.io.File

/**
 * Per-app language override without appcompat: a tiny file next to the store
 * holds the chosen tag ("en"/"nl") or nothing for "follow the system". The
 * activity wraps its base context so every resource lookup — including
 * stringResource() in Compose — resolves against the chosen locale; changing
 * the language recreates the activity.
 */
object LocaleHelper {

    private fun file(context: Context): File = File(context.filesDir, "lang.txt")

    fun savedTag(context: Context): String? =
        runCatching { file(context).readText().trim().ifBlank { null } }.getOrNull()

    fun save(context: Context, tag: String?) {
        runCatching {
            if (tag == null) file(context).delete() else file(context).writeText(tag)
        }
    }

    fun wrap(base: Context, tag: String?): Context {
        if (tag == null) return base
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList.forLanguageTags(tag))
        return base.createConfigurationContext(config)
    }
}