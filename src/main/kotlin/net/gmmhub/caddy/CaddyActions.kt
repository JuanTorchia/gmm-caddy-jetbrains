package net.gmmhub.caddy

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer

abstract class CaddyProjectAction : DumbAwareAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
    }
}

class CaddyRestartServerAction : CaddyProjectAction() {
    override fun actionPerformed(e: AnActionEvent) {
        CaddyLspIntegrationProvider.restart(e.project ?: return)
    }
}

/** Chooses the Caddy catalog used by this project; 0.1.0 currently bundles the 2.11.9 catalog. */
class CaddySelectVersionAction : CaddyProjectAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val settings = CaddyProjectSettings.getInstance(project)
        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(CaddySettings.SUPPORTED_VERSIONS.keys.toList())
            .setTitle("Caddy Version for This Project")
            .setRenderer(textListCellRenderer { version ->
                val label = CaddySettings.SUPPORTED_VERSIONS[version] ?: version
                if (version == settings.version) "$label (active)" else label
            })
            .setSelectedValue(settings.version, true)
            .setItemChosenCallback { version ->
                settings.version = version
                CaddyLspIntegrationProvider.restart(project)
            }
            .createPopup()
            .showInBestPositionFor(e.dataContext)
    }
}

abstract class CaddyFileAction : CaddyProjectAction() {
    override fun update(e: AnActionEvent) {
        super.update(e)
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        e.presentation.isEnabledAndVisible = e.project != null && file != null && CaddyFiles.isCaddyConfig(file)
    }

    protected fun file(e: AnActionEvent) = e.getData(CommonDataKeys.VIRTUAL_FILE)

    protected fun save() = FileDocumentManager.getInstance().saveAllDocuments()
}

class CaddyValidateAction : CaddyFileAction() {
    override fun actionPerformed(e: AnActionEvent) {
        save()
        CaddyConfigTest.validate(e.project ?: return, file(e))
    }
}

class CaddyAdaptAction : CaddyFileAction() {
    override fun actionPerformed(e: AnActionEvent) {
        save()
        CaddyConfigTest.adapt(e.project ?: return, file(e))
    }
}

class CaddyFormatAction : CaddyFileAction() {
    override fun actionPerformed(e: AnActionEvent) {
        save()
        CaddyConfigTest.format(e.project ?: return, file(e))
    }
}

class CaddyHashPasswordAction : CaddyProjectAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val password = Messages.showPasswordDialog(
            project,
            "Password to hash with caddy hash-password. The result will be copied to the clipboard.",
            "Hash Password for basic_auth",
            null,
        ) ?: return
        if (password.isNotEmpty()) CaddyConfigTest.hashPassword(project, password)
    }
}

internal object CaddyLinks {
    const val REPOSITORY = "https://github.com/JuanTorchia/gmm-caddy-jetbrains"
    const val NEW_ISSUE = "$REPOSITORY/issues/new/choose"
    const val DISCUSSIONS = "$REPOSITORY/discussions"
    const val REVIEWS = "https://plugins.jetbrains.com/plugin/37054-caddyfile-gmm-/reviews"
}

/** Help menu entry that opens the repository to star it, report an issue or ask a question. */
class CaddyGitHubAction : DumbAwareAction() {
    private val destinations = linkedMapOf(
        "Star on GitHub" to CaddyLinks.REPOSITORY,
        "Report an Issue" to CaddyLinks.NEW_ISSUE,
        "Ask in GitHub Discussions" to CaddyLinks.DISCUSSIONS,
    )

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun actionPerformed(e: AnActionEvent) {
        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(destinations.keys.toList())
            .setTitle("Caddyfile (GMM) on GitHub")
            .setItemChosenCallback { BrowserUtil.browse(destinations.getValue(it)) }
            .createPopup()
            .showInBestPositionFor(e.dataContext)
    }
}
