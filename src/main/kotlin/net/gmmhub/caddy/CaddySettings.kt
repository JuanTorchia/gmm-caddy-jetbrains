package net.gmmhub.caddy

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

/** Application-wide settings, sent to the language server as the `caddy` configuration section. */
@Service(Service.Level.APP)
@State(name = "CaddySettings", storages = [Storage("gmm-caddy.xml")])
class CaddySettings : SimplePersistentStateComponent<CaddySettings.SettingsState>(SettingsState()) {

    class SettingsState : BaseState() {
        var nodePath by string()
        var caddyPath by string()
        var validationEnabled by property(true)
        var unknownDirectives by property(true)
        var ignoredDirectives by string()
        var missingFiles by property(true)
        var validatePlaceholders by property(true)
        var tlsLintEnabled by property(true)
        var tlsProfile by string(DEFAULT_TLS_PROFILE)
        var tlsDisabledRules by string()
        var securityLintEnabled by property(true)
        var securityDisabledRules by string()
        var certificateDiagnostics by property(true)
        var expiryWarningDays by property(DEFAULT_EXPIRY_WARNING_DAYS)
        var certificatesOutsideProject by property(false)
        var completionEnabled by property(true)
        var certViewCodeLens by property(true)
    }

    /** Node.js executable; empty means "find node on PATH". */
    var nodePath: String
        get() = state.nodePath.orEmpty()
        set(value) {
            state.nodePath = value.trim().ifEmpty { null }
        }

    /** caddy executable for `caddy validate`, `caddy adapt` and `caddy fmt`. */
    var caddyPath: String
        get() = state.caddyPath.orEmpty()
        set(value) {
            state.caddyPath = value.trim().ifEmpty { null }
        }

    var validationEnabled: Boolean
        get() = state.validationEnabled
        set(value) {
            state.validationEnabled = value
        }

    var unknownDirectives: Boolean
        get() = state.unknownDirectives
        set(value) {
            state.unknownDirectives = value
        }

    /** Directive names never reported as unknown, separated by spaces, commas or new lines. */
    var ignoredDirectives: String
        get() = state.ignoredDirectives.orEmpty()
        set(value) {
            state.ignoredDirectives = normalizeList(value)
        }

    var missingFiles: Boolean
        get() = state.missingFiles
        set(value) {
            state.missingFiles = value
        }

    var validatePlaceholders: Boolean
        get() = state.validatePlaceholders
        set(value) {
            state.validatePlaceholders = value
        }

    var tlsLintEnabled: Boolean
        get() = state.tlsLintEnabled
        set(value) {
            state.tlsLintEnabled = value
        }

    var tlsProfile: String
        get() = state.tlsProfile?.takeIf { it in TLS_PROFILES } ?: DEFAULT_TLS_PROFILE
        set(value) {
            state.tlsProfile = value
        }

    var tlsDisabledRules: String
        get() = state.tlsDisabledRules.orEmpty()
        set(value) {
            state.tlsDisabledRules = normalizeList(value)
        }

    var securityLintEnabled: Boolean
        get() = state.securityLintEnabled
        set(value) {
            state.securityLintEnabled = value
        }

    var securityDisabledRules: String
        get() = state.securityDisabledRules.orEmpty()
        set(value) {
            state.securityDisabledRules = normalizeList(value)
        }

    var certificateDiagnostics: Boolean
        get() = state.certificateDiagnostics
        set(value) {
            state.certificateDiagnostics = value
        }

    var expiryWarningDays: Int
        get() = state.expiryWarningDays.coerceAtLeast(0)
        set(value) {
            state.expiryWarningDays = value.coerceAtLeast(0)
        }

    /** Read certificate and key files outside the project (VS Code: `allowOutsideWorkspace`). */
    var certificatesOutsideProject: Boolean
        get() = state.certificatesOutsideProject
        set(value) {
            state.certificatesOutsideProject = value
        }

    var completionEnabled: Boolean
        get() = state.completionEnabled
        set(value) {
            state.completionEnabled = value
        }

    /** Show "Open in CertView" above certificate directives; only applies when CertView is installed. */
    var certViewCodeLens: Boolean
        get() = state.certViewCodeLens
        set(value) {
            state.certViewCodeLens = value
        }

    /** Disables one TLS or security rule everywhere. */
    fun disableRule(code: String) {
        when {
            code in TLS_RULES -> tlsDisabledRules = "$tlsDisabledRules $code"
            code in SECURITY_RULES -> securityDisabledRules = "$securityDisabledRules $code"
        }
    }

    /**
     * The `caddy` section of the VS Code extension's settings. [projectIgnoredDirectives] and [projectTlsProfile]
     * come from [CaddyProjectSettings]; [certViewInstalled] hides the CertView CodeLens when nothing can open it.
     */
    fun asLspConfiguration(
        projectIgnoredDirectives: List<String> = emptyList(),
        projectTlsProfile: String? = null,
        projectVersion: String = DEFAULT_CADDY_VERSION,
        certViewInstalled: Boolean = false,
    ): Map<String, Any> = mapOf(
        "version" to projectVersion,
        "validate" to mapOf(
            "enable" to validationEnabled,
            "unknownDirectives" to unknownDirectives,
            "ignoredDirectives" to (splitList(ignoredDirectives) + projectIgnoredDirectives).distinct(),
            "missingFiles" to missingFiles,
            "placeholders" to validatePlaceholders,
        ),
        "tls" to mapOf(
            "profile" to (projectTlsProfile ?: tlsProfile),
            "lint" to mapOf("enable" to tlsLintEnabled, "disabledRules" to splitList(tlsDisabledRules)),
        ),
        "security" to mapOf(
            "lint" to mapOf("enable" to securityLintEnabled, "disabledRules" to splitList(securityDisabledRules)),
        ),
        "certificates" to mapOf(
            "diagnostics" to certificateDiagnostics,
            "expiryWarningDays" to expiryWarningDays,
            "allowOutsideWorkspace" to certificatesOutsideProject,
        ),
        "completion" to mapOf("enable" to completionEnabled),
        "certView" to mapOf("codeLens" to (certViewCodeLens && certViewInstalled)),
    )

    companion object {
        const val DEFAULT_TLS_PROFILE = "intermediate"
        const val DEFAULT_EXPIRY_WARNING_DAYS = 30
        const val DEFAULT_CADDY_VERSION = "2.11.9"

        /** The catalog bundled in language server 0.1.0 currently targets Caddy 2.11.9. */
        val SUPPORTED_VERSIONS: Map<String, String> = linkedMapOf(
            DEFAULT_CADDY_VERSION to "Caddy 2.11.9 (bundled catalog)",
        )

        /** Same profiles as the VS Code `caddy.tls.profile` setting. */
        val TLS_PROFILES: Map<String, String> = linkedMapOf(
            "intermediate" to "Mozilla intermediate (TLSv1.2 and TLSv1.3)",
            "modern" to "Mozilla modern (TLSv1.3 only)",
        )

        val TLS_RULES = listOf(
            "tls-weak-protocol", "tls-protocol-not-in-profile", "tls-weak-cipher", "tls-cipher-not-in-profile",
            "tls-hsts-short-max-age", "tls-secrets-log", "tls-insecure-skip-verify",
        )

        val SECURITY_RULES = listOf(
            "sec-admin-exposed", "sec-basic-auth-plaintext", "sec-internal-ca-public",
            "sec-on-demand-unrestricted", "sec-proxy-host-placeholder", "sec-client-auth-not-inherited",
        )

        private val SEPARATORS = Regex("""[\s,;]+""")

        fun splitList(value: String?): List<String> = value.orEmpty().split(SEPARATORS).filter { it.isNotEmpty() }.distinct()

        /** Stored lists are space separated; an empty list is not stored. */
        fun normalizeList(value: String?): String? = splitList(value).joinToString(" ").ifEmpty { null }

        fun getInstance(): CaddySettings = service()
    }
}
