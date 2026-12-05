package net.gmmhub.caddy

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.OpenFileDescriptor
import com.intellij.openapi.fileTypes.PlainTextFileType
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.text.StringUtil
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.testFramework.LightVirtualFile
import java.io.File
import java.awt.datatransfer.StringSelection
import com.intellij.openapi.ide.CopyPasteManager

/** Optional integrations with a local Caddy binary. The language server itself never runs Caddy. */
internal object CaddyConfigTest {
    private const val TIMEOUT_MS = 30_000
    private val FILE_LINE = Regex("""(?m)((?:[A-Za-z]:)?[^\s:\"']*(?:Caddyfile[^\s:\"']*|[^\s:\"']+\.caddyfile)):(\d+)""")
    private val LINE_ONLY = Regex("""(?i)\bline\s+(\d+)\b""")
    private val PASSWORD_HASH = Regex("""\$(?:2[abxy]?|argon2id)\$\S+""")

    data class Location(val path: String, val line: Int)

    fun validateCommand(caddy: File, config: VirtualFile): GeneralCommandLine =
        command(caddy, config, "validate", "--config", config.path, "--adapter", "caddyfile")

    fun adaptCommand(caddy: File, config: VirtualFile): GeneralCommandLine =
        command(caddy, config, "adapt", "--config", config.path, "--adapter", "caddyfile", "--pretty")

    fun formatCommand(caddy: File, config: VirtualFile): GeneralCommandLine =
        command(caddy, config, "fmt", "--overwrite", config.path)

    fun errorLocation(output: String, config: VirtualFile): Location? {
        FILE_LINE.find(output)?.let { match ->
            val raw = match.groupValues[1]
            val path = when {
                File(raw).isAbsolute -> raw
                raw == config.name -> config.path
                else -> File(config.parent?.path.orEmpty(), raw).path
            }
            return Location(path, match.groupValues[2].toInt())
        }
        return LINE_ONLY.find(output)?.groupValues?.get(1)?.toIntOrNull()?.let { Location(config.path, it) }
    }

    fun validate(project: Project, config: VirtualFile?) = run(project, config, Operation.VALIDATE)

    fun adapt(project: Project, config: VirtualFile?) = run(project, config, Operation.ADAPT)

    fun format(project: Project, config: VirtualFile?) = run(project, config, Operation.FORMAT)

    fun parseHash(output: String): String? = output.lineSequence().map(String::trim).firstOrNull(PASSWORD_HASH::matches)

    fun hashPassword(project: Project, password: String) {
        val caddy = when (val lookup = CaddyExecutables.resolve("caddy", CaddySettings.getInstance().caddyPath)) {
            is ExecutableLookup.Found -> lookup.executable
            is ExecutableLookup.ConfiguredPathInvalid ->
                return notifyMissing(project, "The configured Caddy executable <code>${lookup.path}</code> is not executable.")
            ExecutableLookup.NotOnPath ->
                return notifyMissing(project, "Caddy was not found on PATH. Install it or set its path in Caddyfile settings.")
        }
        object : Task.Backgroundable(project, "Hashing password with Caddy", true) {
            override fun run(indicator: ProgressIndicator) {
                val handler = CapturingProcessHandler(GeneralCommandLine(caddy.path, "hash-password"))
                handler.processInput.use { input -> input.write("$password\n$password\n".toByteArray()) }
                val result = handler.runProcessWithProgressIndicator(indicator, TIMEOUT_MS)
                val hash = if (result.exitCode == 0) parseHash(result.stdout) else null
                if (hash == null) {
                    notify(project, "caddy hash-password failed", result.stderr, NotificationType.ERROR, null)
                    return
                }
                CopyPasteManager.getInstance().setContents(StringSelection(hash))
                CaddyNotifications.group().createNotification(
                    "Password hash copied",
                    "The bcrypt/Argon2 hash is on the clipboard; the password was sent to Caddy only over stdin.",
                    NotificationType.INFORMATION,
                ).notify(project)
            }
        }.queue()
    }

    private fun run(project: Project, config: VirtualFile?, operation: Operation) {
        if (config == null || !CaddyFiles.isCaddyConfig(config)) return
        val caddy = when (val lookup = CaddyExecutables.resolve("caddy", CaddySettings.getInstance().caddyPath)) {
            is ExecutableLookup.Found -> lookup.executable
            is ExecutableLookup.ConfiguredPathInvalid ->
                return notifyMissing(project, "The configured Caddy executable <code>${lookup.path}</code> is not executable.")
            ExecutableLookup.NotOnPath ->
                return notifyMissing(project, "Caddy was not found on PATH. Install it or set its path in Caddyfile settings.")
        }
        object : Task.Backgroundable(project, operation.progressTitle, true) {
            override fun run(indicator: ProgressIndicator) {
                val commandLine = when (operation) {
                    Operation.VALIDATE -> validateCommand(caddy, config)
                    Operation.ADAPT -> adaptCommand(caddy, config)
                    Operation.FORMAT -> formatCommand(caddy, config)
                }
                val result = CapturingProcessHandler(commandLine).runProcessWithProgressIndicator(indicator, TIMEOUT_MS)
                val output = (result.stderr + if (operation == Operation.ADAPT && result.exitCode == 0) "" else result.stdout).trim()
                if (result.exitCode == 0 && !result.isTimeout) {
                    when (operation) {
                        Operation.ADAPT -> openAdaptedJson(project, result.stdout)
                        Operation.FORMAT -> {
                            config.refresh(false, false)
                            notify(project, "caddy fmt: ${config.name} formatted", output, NotificationType.INFORMATION, config)
                        }
                        Operation.VALIDATE ->
                            notify(project, "caddy validate: ${config.name} is valid", output, NotificationType.INFORMATION, config)
                    }
                } else {
                    val reason = if (result.isTimeout) "Caddy did not finish within 30 seconds." else output
                    notify(project, "${operation.command}: ${config.name} failed", reason, NotificationType.ERROR, config)
                }
            }
        }.queue()
    }

    private fun command(caddy: File, config: VirtualFile, vararg args: String): GeneralCommandLine =
        GeneralCommandLine(caddy.path, *args).withWorkingDirectory(config.parent.toNioPath())

    private fun openAdaptedJson(project: Project, json: String) {
        ApplicationManager.getApplication().invokeLater {
            val file = LightVirtualFile("${project.name}-caddy-adapted.json", PlainTextFileType.INSTANCE, json).apply { isWritable = false }
            FileEditorManager.getInstance(project).openFile(file, true)
        }
    }

    private fun notifyMissing(project: Project, reason: String) {
        CaddyNotifications.group()
            .createNotification("Cannot run Caddy", reason, NotificationType.WARNING)
            .addAction(NotificationAction.createSimpleExpiring("Configure Caddy…") {
                ShowSettingsUtil.getInstance().showSettingsDialog(project, CaddyConfigurable::class.java)
            })
            .notify(project)
    }

    private fun notify(
        project: Project,
        title: String,
        output: String,
        type: NotificationType,
        config: VirtualFile?,
    ) {
        val body = output.ifEmpty { "Command completed without output." }
        val notification = CaddyNotifications.group().createNotification(
            title,
            "<pre>${StringUtil.escapeXmlEntities(body)}</pre>",
            type,
        )
        config?.let { errorLocation(output, it) }?.let { location ->
            notification.addAction(NotificationAction.createSimple("Go to ${File(location.path).name}:${location.line}") {
                LocalFileSystem.getInstance().refreshAndFindFileByPath(location.path)?.let {
                    OpenFileDescriptor(project, it, location.line - 1, 0).navigate(true)
                }
            })
        }
        notification.notify(project)
    }

    private enum class Operation(val command: String, val progressTitle: String) {
        VALIDATE("caddy validate", "Validating Caddyfile"),
        ADAPT("caddy adapt", "Adapting Caddyfile to JSON"),
        FORMAT("caddy fmt", "Formatting Caddyfile"),
    }
}
