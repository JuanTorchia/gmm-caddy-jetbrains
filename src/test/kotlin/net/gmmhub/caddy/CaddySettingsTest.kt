package net.gmmhub.caddy

import org.eclipse.lsp4j.Diagnostic
import org.eclipse.lsp4j.Position
import org.eclipse.lsp4j.Range
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaddySettingsTest {
    @Test
    fun `splits and normalizes lists`() {
        assertEquals(listOf("crowdsec", "rate_limit"), CaddySettings.splitList(" crowdsec,rate_limit; crowdsec "))
        assertEquals("a b", CaddySettings.normalizeList("a, b"))
        assertNull(CaddySettings.normalizeList(" ,; "))
    }

    @Test
    fun `sends the language server settings layout`() {
        val settings = CaddySettings()
        settings.ignoredDirectives = "crowdsec"
        settings.tlsDisabledRules = "tls-secrets-log"
        val config = settings.asLspConfiguration(listOf("cache"), "modern", "2.11.9", false)
        @Suppress("UNCHECKED_CAST")
        val validate = config["validate"] as Map<String, Any>
        assertEquals(listOf("crowdsec", "cache"), validate["ignoredDirectives"])
        assertEquals(true, validate["missingFiles"])
        assertEquals(true, validate["placeholders"])
        @Suppress("UNCHECKED_CAST")
        val tls = config["tls"] as Map<String, Any>
        assertEquals("modern", tls["profile"])
        assertEquals(mapOf("codeLens" to false), config["certView"])
        assertEquals("2.11.9", config["version"])
    }

    @Test
    fun `disables known TLS and security rules`() {
        val settings = CaddySettings()
        settings.disableRule("tls-secrets-log")
        settings.disableRule("sec-admin-exposed")
        settings.disableRule("unknown-rule")
        assertEquals("tls-secrets-log", settings.tlsDisabledRules)
        assertEquals("sec-admin-exposed", settings.securityDisabledRules)
    }

    @Test
    fun `offers Caddy quick fixes`() {
        val diagnostic = Diagnostic().apply {
            setCode("unknown-global-option")
            range = Range(Position(2, 0), Position(2, 5))
        }
        val fixes = CaddyQuickFixes.forDiagnostic(diagnostic, """Unknown global option "crowdsec". It is not part of Caddy""")
        assertEquals(listOf("Ignore unknown Caddy module name 'crowdsec' in this project"), fixes.map { it.text })
        assertTrue(CaddyQuickFixes.isLintRule("cert-expired"))
        assertEquals("  # gmm-lint-disable-next-line tls-weak-protocol\n", CaddyQuickFixes.suppressionComment("  protocols tls1.1", "tls-weak-protocol"))
    }
}
