package tools.fmc.companion

import java.util.Locale

internal fun speechLocale(locale: Locale, installed: List<String>): String {
    val tags = installed.map { Locale.forLanguageTag(it.replace('_', '-')) }
    return (tags.firstOrNull { it.toLanguageTag() == locale.toLanguageTag() }
        ?: tags.firstOrNull { it.language == locale.language && it.language.isNotBlank() }
        ?: locale).toLanguageTag()
}

internal class SpeechEndpoint(val url: String, val model: String, val token: String) {
    fun valid(): Boolean = runCatching {
        val uri = java.net.URI(url)
        uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.rawUserInfo == null &&
            uri.rawFragment == null && uri.rawQuery == null && uri.port in -1..65535 &&
            model.isNotBlank() && token.isNotBlank() && (model + token).none { it.isISOControl() }
    }.getOrDefault(false)
}

internal fun speechProviders(
    priority: TranscribePriority,
    uploadAllowed: Boolean,
    local: SpeechProvider,
    hosted: SpeechProvider?,
): List<SpeechProvider> {
    if (!uploadAllowed || hosted == null) return listOf(local)
    return if (priority == TranscribePriority.HOSTED_FIRST) listOf(hosted, local) else listOf(local, hosted)
}

internal class SpeechProvider(val id: String, val recognize: suspend (ByteArray) -> String)
