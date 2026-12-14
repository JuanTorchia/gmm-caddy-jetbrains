package net.gmmhub.caddy

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.bindIntText
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer

/** Settings | Languages & Frameworks | Caddyfile: shared project settings on top. */
class CaddyConfigurable(private val project: Project) : BoundConfigurable("Caddyfile") {
    private val settings = CaddySettings.getInstance()
    private val projectSettings = CaddyProjectSettings.getInstance(project)

    override fun createPanel(): DialogPanel = panel {
        if (!project.isDefault) {
            group("This Project") {
                row("Caddy version:") {
                    comboBox(
                        CaddySettings.SUPPORTED_VERSIONS.keys,
                        textListCellRenderer { CaddySettings.SUPPORTED_VERSIONS[it] ?: it },
                    ).bindItem(
                        { projectSettings.version },
                        { projectSettings.version = it ?: CaddySettings.DEFAULT_CADDY_VERSION },
                    ).comment("The bundled catalog currently targets Caddy 2.11.9. Stored in <code>.idea/gmm-caddy.xml</code>.")
                }
                row("$IGNORED_DIRECTIVES_LABEL:") {
                    textField()
                        .bindText(projectSettings::ignoredDirectives)
                        .align(AlignX.FILL)
                        .comment("Names supplied by Caddy modules. Stored in <code>.idea/gmm-caddy.xml</code>, so the team shares them.")
                }
                row("Mozilla TLS profile:") {
                    comboBox(
                        listOf(USE_DEFAULT) + CaddySettings.TLS_PROFILES.keys,
                        textListCellRenderer { if (it == USE_DEFAULT) "Same as all projects" else CaddySettings.TLS_PROFILES[it] ?: it },
                    ).bindItem(
                        { projectSettings.tlsProfile ?: USE_DEFAULT },
                        { projectSettings.tlsProfile = it?.takeIf { profile -> profile != USE_DEFAULT } },
                    )
                }
            }
        }
        group("All Projects") {
            row("Node.js executable:") {
                textFieldWithBrowseButton(
                    FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor().withTitle("Select Node.js Executable"),
                ).bindText(settings::nodePath)
                    .align(AlignX.FILL)
                    .comment("Leave empty to use <code>node</code> from PATH. Node.js runs the language server.")
            }
            row("caddy executable:") {
                textFieldWithBrowseButton(
                    FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor().withTitle("Select caddy Executable"),
                ).bindText(settings::caddyPath)
                    .align(AlignX.FILL)
                    .comment("Used by <i>Validate</i>, <i>Adapt to JSON</i>, and <i>Format with caddy fmt</i>. Leave empty for PATH.")
            }
            row {
                checkBox("Validate Caddyfiles")
                    .bindSelected(settings::validationEnabled)
                    .comment("Structure, placement, matchers, imports, placeholders, and module names are checked while editing.")
            }
            indent {
                row {
                    checkBox("Report unknown directives")
                        .bindSelected(settings::unknownDirectives)
                }
                row("$IGNORED_DIRECTIVES_LABEL:") {
                    textField()
                        .bindText(settings::ignoredDirectives)
                        .align(AlignX.FILL)
                        .comment("Separated by spaces or commas. Use this for directives and options supplied by Caddy modules.")
                }
                row {
                    checkBox(MISSING_FILES_LABEL)
                        .bindSelected(settings::missingFiles)
                        .comment("Includes imports and certificate files. Turn off when they only exist on the server.")
                }
                row {
                    checkBox("Check request placeholders and snippet arguments")
                        .bindSelected(settings::validatePlaceholders)
                }
            }
            row {
                checkBox("Check TLS settings against the Mozilla profile:")
                    .bindSelected(settings::tlsLintEnabled)
                comboBox(
                    CaddySettings.TLS_PROFILES.keys,
                    textListCellRenderer { CaddySettings.TLS_PROFILES[it] ?: it },
                ).bindItem(
                    { settings.tlsProfile },
                    { settings.tlsProfile = it ?: CaddySettings.DEFAULT_TLS_PROFILE },
                )
            }
            indent {
                row("Turned-off TLS rules:") {
                    textField()
                        .bindText(settings::tlsDisabledRules)
                        .align(AlignX.FILL)
                        .comment(CaddySettings.TLS_RULES.joinToString(", ", prefix = "Rule IDs: "))
                }
            }
            row {
                checkBox("Report security misconfigurations")
                    .bindSelected(settings::securityLintEnabled)
                    .comment("Exposed admin API, plaintext basic auth, unrestricted on-demand TLS, and unsafe proxy targets.")
            }
            indent {
                row("Turned-off security rules:") {
                    textField()
                        .bindText(settings::securityDisabledRules)
                        .align(AlignX.FILL)
                        .comment(CaddySettings.SECURITY_RULES.joinToString(", ", prefix = "Rule IDs: "))
                }
            }
            row {
                checkBox("Inspect certificates and keys")
                    .bindSelected(settings::certificateDiagnostics)
                    .comment("Expired or expiring certificates, keys that do not match, names outside the SANs and incomplete chains. Private keys are never shown.")
            }
            indent {
                row("Warn days before expiry:") {
                    intTextField(0..3650)
                        .bindIntText(settings::expiryWarningDays)
                }
                row {
                    checkBox("Read certificates outside the project")
                        .bindSelected(settings::certificatesOutsideProject)
                        .comment("For example <code>/etc/letsencrypt/live/…</code> on this machine. Off: such files are skipped.")
                }
            }
            row {
                checkBox("Complete directives and values")
                    .bindSelected(settings::completionEnabled)
            }
            row {
                checkBox("Show \"Open in CertView\" above certificate directives")
                    .bindSelected(settings::certViewCodeLens)
                    .comment(
                        if (CaddyCertView.isInstalled()) {
                            "Opens the certificate in the CertView X.509 plugin."
                        } else {
                            "Needs the free <a href=\"https://plugins.jetbrains.com/plugin/30727-x-509-certificate-viewer\">CertView X.509</a> plugin."
                        },
                    )
            }
        }
    }

    override fun apply() {
        super.apply()
        CaddyLspIntegrationProvider.resetNodeWarnings()
        ProjectManager.getInstance().openProjects.forEach(CaddyLspIntegrationProvider::restart)
    }

    companion object {
        const val MISSING_FILES_LABEL = "Report missing imported and certificate files"
        const val IGNORED_DIRECTIVES_LABEL = "Ignored module names"

        private const val USE_DEFAULT = ""
    }
}
