package net.gmmhub.caddy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CaddyDetectionTest {
    @Test
    fun `matches standard Caddyfile names`() {
        listOf("Caddyfile", "Caddyfile.dev", "Caddyfile-docker", "site.caddyfile", "site.Caddyfile", "snippet.caddy")
            .forEach { assertTrue(it, CaddyDetection.matchesByName(it)) }
        listOf("caddyfile", "Caddyfiletxt", "site.conf", "notes.txt").forEach {
            assertFalse(it, CaddyDetection.matchesByName(it))
        }
    }
}
