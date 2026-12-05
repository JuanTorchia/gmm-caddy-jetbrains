package net.gmmhub.caddy

import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.testFramework.LightVirtualFile
import org.jetbrains.plugins.textmate.TextMateLanguage
import org.jetbrains.plugins.textmate.language.syntax.highlighting.TextMateSyntaxHighlighterFactory

/**
 * TextMate picks a grammar by exact file name or extension only; it ignores `filenamePatterns`.
 * Every file this plugin treats as a Caddyfile is highlighted as if it were named `Caddyfile`.
 * Other TextMate files go to the next factory, so plugins that use the same technique keep working.
 */
class CaddySyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    private val textMate = TextMateSyntaxHighlighterFactory()

    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter {
        if (virtualFile != null && CaddyFiles.isCaddyConfig(virtualFile)) {
            return textMate.getSyntaxHighlighter(project, GRAMMAR_FILE)
        }
        val next = getLanguageFactory().allForLanguage(TextMateLanguage.LANGUAGE).firstOrNull { it !is CaddySyntaxHighlighterFactory }
        return (next ?: textMate).getSyntaxHighlighter(project, virtualFile)
    }

    companion object {
        private val GRAMMAR_FILE = LightVirtualFile("Caddyfile")

        internal fun grammarFile(file: VirtualFile?): VirtualFile? =
            if (file != null && CaddyFiles.isCaddyConfig(file)) GRAMMAR_FILE else file
    }
}
