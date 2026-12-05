package net.gmmhub.caddy

import com.google.gson.JsonPrimitive
import com.intellij.codeInsight.intention.IntentionAction
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.extensions.PluginAware
import com.intellij.openapi.extensions.PluginDescriptor
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.Key
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspClientManager
import com.intellij.platform.lsp.api.LspIntegrationProvider
import com.intellij.platform.lsp.api.LspClient
import com.intellij.platform.lsp.api.ProjectWideLspClientDescriptor
import com.intellij.platform.lsp.api.customization.LspCodeLensCustomizer
import com.intellij.platform.lsp.api.customization.LspCodeLensSupport
import com.intellij.platform.lsp.api.customization.LspCommandsCustomizer
import com.intellij.platform.lsp.api.customization.LspCommandsSupport
import com.intellij.platform.lsp.api.customization.LspCustomization
import com.intellij.platform.lsp.api.customization.LspDiagnosticsCustomizer
import com.intellij.platform.lsp.api.customization.LspDiagnosticsSupport
import com.intellij.platform.lsp.api.customization.LspFormattingCustomizer
import com.intellij.platform.lsp.api.customization.LspFormattingSupport
import org.eclipse.lsp4j.CodeLens
import org.eclipse.lsp4j.Command
import org.eclipse.lsp4j.ConfigurationItem
import org.eclipse.lsp4j.Diagnostic
import java.awt.event.MouseEvent
import java.io.File
import java.nio.file.Path

class CaddyLspIntegrationProvider : LspIntegrationProvider, PluginAware {
    private lateinit var plugin: PluginDescriptor

    override fun setPluginDescriptor(pluginDescriptor: PluginDescriptor) {
        plugin = pluginDescriptor
    }

    override fun fileOpened(
        project: Project,
        file: VirtualFile,
        clientStarter: LspIntegrationProvider.LspClientStarter,
    ) {
        if (!CaddyFiles.isCaddyConfig(file)) return
        when (val node = CaddyExecutables.resolve("node", CaddySettings.getInstance().nodePath)) {
            is ExecutableLookup.Found -> {
                val serverScript = CaddyPlugin.serverScript(plugin.pluginPath)
                clientStarter.ensureClientStarted(CaddyLspClientDescriptor(project, node.executable, serverScript))
            }
            is ExecutableLookup.ConfiguredPathInvalid -> notifyNodeUnavailable(
                project,
                "The configured Node.js executable <code>${node.path}</code> does not exist or is not executable.",
            )
            ExecutableLookup.NotOnPath -> notifyNodeUnavailable(
                project,
                "Node.js 24 or newer was not found on PATH. Install it or set its path in Caddyfile settings.",
            )
        }
    }

    private fun notifyNodeUnavailable(project: Project, reason: String) {
        if (project.getUserData(NODE_WARNING_SHOWN) == true) return
        project.putUserData(NODE_WARNING_SHOWN, true)
        CaddyNotifications.group()
            .createNotification(
                "Caddyfile language server unavailable",
                "$reason Validation, completion, hover, and navigation need it. Syntax highlighting still works.",
                NotificationType.WARNING,
            )
            .addAction(NotificationAction.createSimpleExpiring("Configure Node.js…") {
                ShowSettingsUtil.getInstance().showSettingsDialog(project, CaddyConfigurable::class.java)
            })
            .notify(project)
    }

    companion object {
        private val NODE_WARNING_SHOWN = Key.create<Boolean>("caddy.node.warning.shown")

        /** Lets a settings change report a still-missing Node.js again. */
        fun resetNodeWarnings() {
            ProjectManager.getInstance().openProjects.forEach { it.putUserData(NODE_WARNING_SHOWN, null) }
        }

        /** Restarts the server so it reads the settings again; files still open start it if it was not running. */
        fun restart(project: Project) {
            project.putUserData(NODE_WARNING_SHOWN, null)
            LspClientManager.getInstance(project).stopAndRestartClientsIfNeeded(CaddyLspIntegrationProvider::class.java)
        }
    }
}

internal object CaddyNotifications {
    fun group() = NotificationGroupManager.getInstance().getNotificationGroup("Caddyfile (GMM)")
}

private class CaddyLspClientDescriptor(
    project: Project,
    private val node: File,
    private val serverScript: Path,
) : ProjectWideLspClientDescriptor(project, "Caddyfile") {

    override fun isSupportedFile(file: VirtualFile): Boolean = CaddyFiles.isCaddyConfig(file)

    override fun createCommandLine(): GeneralCommandLine =
        GeneralCommandLine(node.path, serverScript.toString(), "--stdio")

    override fun getLanguageId(file: VirtualFile): String = "caddyfile"

    override fun getWorkspaceConfiguration(item: ConfigurationItem): Any? =
        if (item.section == "caddy") {
            CaddyProjectSettings.getInstance(project).asLspConfiguration(CaddyCertView.isInstalled())
        } else {
            null
        }

    override val lspCustomization: LspCustomization = object : LspCustomization() {
        // The default only formats through the server when it registers formatting dynamically and the IDE
        // has no formatter; this server declares it statically and TextMate files have the plain-text one.
        override val formattingCustomizer: LspFormattingCustomizer = object : LspFormattingSupport() {
            override fun shouldFormatThisFileExclusivelyByServer(
                file: VirtualFile,
                ideCanFormatThisFileItself: Boolean,
                serverExplicitlyWantsToFormatThisFile: Boolean,
            ): Boolean = true
        }

        override val diagnosticsCustomizer: LspDiagnosticsCustomizer = object : LspDiagnosticsSupport() {
            override fun getMessage(diagnostic: Diagnostic): String = CaddyMessages.forJetBrains(super.getMessage(diagnostic))

            override fun getTooltip(diagnostic: Diagnostic): String = CaddyMessages.forJetBrains(super.getTooltip(diagnostic))

            override fun createAnnotation(
                holder: AnnotationHolder,
                diagnostic: Diagnostic,
                textRange: TextRange,
                quickFixes: List<IntentionAction>,
            ) = super.createAnnotation(holder, diagnostic, textRange, quickFixes + CaddyQuickFixes.forDiagnostic(diagnostic, getMessage(diagnostic)))
        }

        // The server only sends "Open in CertView" lenses when CertView is installed (see getWorkspaceConfiguration).
        override val codeLensCustomizer: LspCodeLensCustomizer = object : LspCodeLensSupport() {
            override fun shouldDisplayCodeLens(file: VirtualFile, codeLens: CodeLens): Boolean {
                codeLens.command?.let { it.title = CaddyCertView.lensTitle(it.title) }
                return codeLens.command?.command != CaddyCertView.OPEN_COMMAND || CaddyCertView.isInstalled()
            }

            override fun codeLensClicked(lspClient: LspClient, contextFile: VirtualFile, command: Command, mouseEvent: MouseEvent?) {
                if (!openInCertView(command)) super.codeLensClicked(lspClient, contextFile, command, mouseEvent)
            }
        }

        override val commandsCustomizer: LspCommandsCustomizer = object : LspCommandsSupport() {
            override fun executeCommand(lspClient: LspClient, contextFile: VirtualFile, command: Command) {
                if (!openInCertView(command)) super.executeCommand(lspClient, contextFile, command)
            }
        }
    }

    private fun openInCertView(command: Command): Boolean {
        if (command.command != CaddyCertView.OPEN_COMMAND) return false
        val uri = command.arguments?.firstOrNull()?.let(::argumentText) ?: return true
        CaddyCertView.open(project, uri)
        return true
    }

    // lsp4j hands command arguments over as Gson elements.
    private fun argumentText(argument: Any): String =
        (argument as? JsonPrimitive)?.asString ?: argument.toString().trim('"')
}

/** Server messages name VS Code settings; point to the JetBrains settings page instead. */
internal object CaddyMessages {
    private const val SETTINGS_PAGE = "Settings | Languages & Frameworks | Caddyfile"

    fun forJetBrains(message: String): String = message
        .replace(
            """Turn off "caddy.validate.missingFiles" if it exists only on the server.""",
            "Turn off '${CaddyConfigurable.MISSING_FILES_LABEL}' in $SETTINGS_PAGE if it exists only on the server.",
        )
        .replace(
            """add it to "caddy.validate.ignoredDirectives".""",
            "add it to '${CaddyConfigurable.IGNORED_DIRECTIVES_LABEL}' in $SETTINGS_PAGE (Alt+Enter does it for this project).",
        )
}
