package tools.fmc.companion

import java.util.Locale
import kotlin.test.*

class SpeechProviderTest {
    @Test fun matchesInstalledLanguage() {
        val locale = Locale.forLanguageTag("en-IN")
        assertEquals("en-IN", speechLocale(locale, listOf("en-US", "en_IN")))
        assertEquals("en-US", speechLocale(locale, listOf("en-US")))
        assertEquals("en-IN", speechLocale(locale, listOf("fr-FR")))
        assertEquals("en-IN", speechLocale(locale, emptyList()))
    }

    @Test fun requiresConsentAndConfigurationInEitherOrder() {
        val local = SpeechProvider("local") { "" }
        val remote = SpeechProvider("remote") { "" }
        for (priority in TranscribePriority.entries) {
            assertEquals(listOf(local), speechProviders(priority, false, local, remote))
            assertEquals(listOf(local), speechProviders(priority, true, local, null))
        }
        assertEquals(listOf(local, remote), speechProviders(TranscribePriority.SYSTEM_FIRST, true, local, remote))
        assertEquals(listOf(remote, local), speechProviders(TranscribePriority.HOSTED_FIRST, true, local, remote))
    }

    @Test fun validatesConfiguration() {
        fun valid(url: String, model: String = "speech", token: String = "test") =
            SpeechEndpoint(url, model, token).valid()
        val url = "https://example.org/transcriptions"
        assertTrue(valid(url))
        assertFalse(valid("http://example.org"))
        assertFalse(valid("https://user@example.org"))
        assertFalse(valid("$url?secret=1"))
        assertFalse(valid("$url#fragment"))
        assertFalse(valid(url, ""))
        assertFalse(valid(url, "test\r\n"))
        assertFalse(valid(url, token = ""))
    }
}
