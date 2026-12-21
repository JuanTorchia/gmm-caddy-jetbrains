package net.gmmhub.caddy

import com.intellij.testFramework.LightVirtualFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jetbrains.plugins.textmate.language.syntax.lexer.TextMateElementType

/** Highlights Caddyfiles with the bundled grammar through the IDE's own TextMate lexer. */
class CaddyGrammarTest : BasePlatformTestCase() {
    private data class Token(val text: String, val scope: String)

    private fun tokenize(text: String): List<Token> {
        val lexer = CaddySyntaxHighlighterFactory().getSyntaxHighlighter(project, LightVirtualFile("Caddyfile")).highlightingLexer
        lexer.start(text)
        return buildList {
            while (lexer.tokenType != null) {
                val scope = (lexer.tokenType as? TextMateElementType)?.scope?.toString().orEmpty()
                add(Token(text.substring(lexer.tokenStart, lexer.tokenEnd), scope))
                lexer.advance()
            }
        }
    }

    private fun List<Token>.scopeOf(text: String): String = first { it.text == text }.scope

    fun `test a placeholder in a matcher definition does not close the site block`() {
        val tokens = tokenize("example.com {\n\t@host host {\$DOMAIN}\n\treverse_proxy @host app:80\n}\n")
        assertEquals("$SITE variable.other.environment.caddyfile", tokens.scopeOf("{\$DOMAIN}"))
        assertEquals("$SITE keyword.other.directive.caddyfile", tokens.scopeOf("reverse_proxy"))
        assertEquals("$SITE punctuation.section.block.end.caddyfile", tokens.scopeOf("}"))
    }

    fun `test placeholders inside expression and quoted matcher arguments stay inside them`() {
        val tokens = tokenize("example.com {\n\t@cel expression `{path}.startsWith(\"/a\")`\n\t@hdr header X-A \"}\"\n\trespond hi\n}\n")
        assertTrue(tokens.scopeOf("{path}").endsWith("variable.other.placeholder.caddyfile"))
        assertEquals(1, tokens.count { it.scope.endsWith("punctuation.section.block.end.caddyfile") })
        assertEquals("$SITE keyword.other.directive.caddyfile", tokens.scopeOf("respond"))
        assertEquals("$SITE punctuation.section.block.end.caddyfile", tokens.scopeOf("}"))
    }

    fun `test an environment placeholder is a site address`() {
        val tokens = tokenize("{\$DOMAIN:localhost} {\n\trespond hi\n}\n")
        assertEquals("$SITE entity.name.section.site.caddyfile variable.other.environment.caddyfile", tokens.scopeOf("{\$DOMAIN:localhost}"))
        assertEquals("$SITE punctuation.section.block.end.caddyfile", tokens.scopeOf("}"))
    }

    fun `test a regex quantifier does not close the site block`() {
        for ((line, quantifier) in listOf(
            "@br path_regexp ^/a{2}\$" to "{2}",
            "@id header_regexp X-Id ^[a-f0-9]{8}\$" to "{8}",
            "@br path_regexp ^/a{2,3}\$" to "{2,3}",
            "@br path_regexp ^/a{2,}\$" to "{2,}",
            "path_regexp ^/a{2}\$" to "{2}",
        )) {
            val tokens = tokenize("example.com {\n\t$line\n\trespond hi\n}\n")
            assertEquals(line, "$SITE keyword.operator.quantifier.regexp.caddyfile", tokens.scopeOf(quantifier))
            assertEquals(line, "$SITE keyword.other.directive.caddyfile", tokens.scopeOf("respond"))
            assertEquals(line, 1, tokens.count { it.scope.endsWith("punctuation.section.block.end.caddyfile") })
            assertEquals(line, "$SITE punctuation.section.block.end.caddyfile", tokens.last { it.text == "}" }.scope)
        }
    }

    fun `test a glued closing brace stays in its token and a standalone one closes the block`() {
        val tokens = tokenize("example.com {\n\thandle {\n\t\t@x path_regexp ^[}]\$\n\t\trespond hi }\n\trespond bye\n}\n")
        assertEquals(2, tokens.count { it.scope.endsWith("punctuation.section.block.end.caddyfile") })
        assertEquals("$SITE keyword.other.directive.caddyfile", tokens.last { it.text == "respond" }.scope)
        assertEquals("$SITE punctuation.section.block.end.caddyfile", tokens.last { it.text == "}" }.scope)
    }

    fun `test the directive that opens a nested block is highlighted`() {
        val tokens = tokenize("example.com {\n\thandle @api {\n\t\trespond hi\n\t}\n}\n")
        assertEquals("$SITE keyword.other.directive.caddyfile", tokens.scopeOf("handle"))
    }

    private companion object {
        const val SITE = "source.caddyfile meta.block.site.caddyfile"
    }
}
