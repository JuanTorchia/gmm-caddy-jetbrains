package net.gmmhub.caddy

import com.intellij.codeInsight.template.impl.TemplateManagerImpl
import com.intellij.codeInsight.template.impl.TemplateSettings
import com.intellij.openapi.actionSystem.IdeActions
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class CaddyLiveTemplatesTest : BasePlatformTestCase() {
    override fun setUp() {
        super.setUp()
        TemplateManagerImpl.setTemplateTesting(testRootDisposable)
    }

    fun `test ports every VS Code snippet`() {
        val names = TemplateSettings.getInstance().templates.filter { it.groupName == "Caddyfile" }.map { it.key }
        assertContainsElements(
            names,
            "site", "global", "proxy", "files", "spa", "php", "@matcher", "snippet",
            "handle_path", "redirwww", "basic_auth", "headers",
        )
    }

    fun `test expands in Caddyfiles`() {
        myFixture.configureByText("Caddyfile", "proxy<caret>")
        myFixture.performEditorAction(IdeActions.ACTION_EXPAND_LIVE_TEMPLATE_BY_TAB)
        TemplateManagerImpl.getTemplateState(myFixture.editor)?.gotoEnd(false)
        assertTrue(myFixture.editor.document.text.contains("reverse_proxy"))
    }

    fun `test keeps Caddy placeholders`() {
        myFixture.configureByText("Caddyfile", "spa<caret>")
        myFixture.performEditorAction(IdeActions.ACTION_EXPAND_LIVE_TEMPLATE_BY_TAB)
        TemplateManagerImpl.getTemplateState(myFixture.editor)?.gotoEnd(false)
        assertTrue(myFixture.editor.document.text.contains("try_files {path} /index.html"))
    }
}
