package net.gmmhub.caddy

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

/**
 * Settings a team shares through `.idea/gmm-caddy.xml`: the directives of the modules its caddy is built with,
 * and the Mozilla TLS profile its servers follow.
 */
@Service(Service.Level.PROJECT)
@State(name = "CaddyProjectSettings", storages = [Storage("gmm-caddy.xml")])
class CaddyProjectSettings : SimplePersistentStateComponent<CaddyProjectSettings.ProjectState>(ProjectState()) {

    class ProjectState : BaseState() {
        var version by string()
        var ignoredDirectives by string()
        var tlsProfile by string()
    }

    var version: String
        get() = state.version?.takeIf { it in CaddySettings.SUPPORTED_VERSIONS } ?: CaddySettings.DEFAULT_CADDY_VERSION
        set(value) {
            state.version = value.takeIf { it in CaddySettings.SUPPORTED_VERSIONS }
        }

    var ignoredDirectives: String
        get() = state.ignoredDirectives.orEmpty()
        set(value) {
            state.ignoredDirectives = CaddySettings.normalizeList(value)
        }

    /** TLS profile for this project; null means the application-wide profile. */
    var tlsProfile: String?
        get() = state.tlsProfile?.takeIf { it in CaddySettings.TLS_PROFILES }
        set(value) {
            state.tlsProfile = value?.takeIf { it in CaddySettings.TLS_PROFILES }
        }

    fun ignoreDirective(name: String) {
        ignoredDirectives = "$ignoredDirectives $name"
    }

    fun asLspConfiguration(certViewInstalled: Boolean): Map<String, Any> =
        CaddySettings.getInstance().asLspConfiguration(
            CaddySettings.splitList(ignoredDirectives),
            tlsProfile,
            version,
            certViewInstalled,
        )

    companion object {
        fun getInstance(project: Project): CaddyProjectSettings = project.service()
    }
}
