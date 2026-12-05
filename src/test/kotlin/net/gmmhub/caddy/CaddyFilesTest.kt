package net.gmmhub.caddy

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.util.io.FileUtil
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.testFramework.LightVirtualFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.io.File

class CaddyFilesTest : BasePlatformTestCase() {
    private lateinit var root: File

    override fun setUp() {
        super.setUp()
        root = FileUtil.createTempDirectory("caddy-files", null)
    }

    override fun tearDown() {
        try {
            FileUtil.delete(root)
        } finally {
            super.tearDown()
        }
    }

    private fun localFile(path: String): VirtualFile {
        val file = File(root, path)
        file.parentFile.mkdirs()
        file.writeText("example.com {\n\trespond \"ok\"\n}\n")
        return LocalFileSystem.getInstance().refreshAndFindFileByIoFile(file)!!
    }

    fun `test recognizes configured names`() {
        listOf("Caddyfile", "Caddyfile.local", "Caddyfile-prod", "sites/app.caddyfile", "snippets/common.caddy")
            .forEach { assertTrue(it, CaddyFiles.isCaddyConfig(localFile(it))) }
    }

    fun `test leaves unrelated files alone`() {
        assertFalse(CaddyFiles.isCaddyConfig(localFile("nginx.conf")))
        assertFalse(CaddyFiles.isCaddyConfig(LightVirtualFile("Caddyfile", "example.com")))
    }

    fun `test overrider moves Caddyfiles to TextMate`() {
        val file = localFile("Caddyfile.dev")
        val byName = FileTypeManager.getInstance().getFileTypeByFileName(file.nameSequence)
        val overridden = CaddyFileTypeOverrider().getOverriddenFileType(file)
        if (byName.name == TEXTMATE_FILE_TYPE) assertNull(overridden) else assertEquals(TEXTMATE_FILE_TYPE, overridden?.name)
    }

    fun `test uses the Caddyfile grammar`() {
        assertEquals("Caddyfile", CaddySyntaxHighlighterFactory.grammarFile(localFile("site.caddyfile"))?.name)
        val other = localFile("notes.txt")
        assertSame(other, CaddySyntaxHighlighterFactory.grammarFile(other))
    }
}
