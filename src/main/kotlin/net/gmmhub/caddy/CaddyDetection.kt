package net.gmmhub.caddy

/** File-name rules shared with gmm-caddy-vscode. */
internal object CaddyDetection {
    fun matchesByName(name: String): Boolean =
        name == "Caddyfile" ||
            name.startsWith("Caddyfile.") ||
            name.startsWith("Caddyfile-") ||
            name.endsWith(".caddyfile", ignoreCase = true) ||
            name.endsWith(".caddy", ignoreCase = true)
}
