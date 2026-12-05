package net.gmmhub.caddy

import com.intellij.testFramework.LightVirtualFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CaddyConfigTestTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun `finds the line Caddy blames`() {
        val config = LightVirtualFile("Caddyfile")
        val output = "adapting config using caddyfile: parsing caddyfile tokens for 'tls': Caddyfile:12 - Error"
        assertEquals(CaddyConfigTest.Location(config.path, 12), CaddyConfigTest.errorLocation(output, config))
        assertNull(CaddyConfigTest.errorLocation("Valid configuration", config))
    }

    @Test
    fun `resolves executables from settings or PATH`() {
        val onPath = File("/usr/bin/caddy")
        assertEquals(ExecutableLookup.Found(onPath), CaddyExecutables.resolve("caddy", "") { onPath })
        assertEquals(ExecutableLookup.NotOnPath, CaddyExecutables.resolve("caddy", " ") { null })
        val missing = File(temp.root, "missing").path
        assertEquals(ExecutableLookup.ConfiguredPathInvalid(missing), CaddyExecutables.resolve("caddy", missing) { onPath })
    }

    @Test
    fun `accepts Caddy password hashes only`() {
        assertEquals("\$2a\$14\$abc", CaddyConfigTest.parseHash("Enter password:\n\$2a\$14\$abc\n"))
        assertNull(CaddyConfigTest.parseHash("hunter2"))
    }
}
