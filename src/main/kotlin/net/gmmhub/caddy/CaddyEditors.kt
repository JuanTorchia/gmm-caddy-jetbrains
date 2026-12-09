package net.gmmhub.caddy

import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import java.util.concurrent.CompletableFuture

internal object CaddyEditors {
    /**
     * Opens [file] through the non-blocking API shared by supported IDEs.
     *
     * The method returns `void` in 261 and `CompletableFuture` in 263, so a
     * direct call compiled against either build is not binary-compatible with
     * the other. Reflection keeps the call on the public API while supporting
     * both descriptors until the minimum supported build advances.
     */
    fun open(
        project: Project,
        file: VirtualFile,
        onOpened: (FileEditorManager) -> Unit = {},
    ) {
        val manager = FileEditorManager.getInstance(project)
        val result = manager.javaClass.getMethod("requestOpenFile", VirtualFile::class.java).invoke(manager, file)
        if (result is CompletableFuture<*>) {
            result.whenComplete { _, error ->
                if (error == null) ApplicationManager.getApplication().invokeLater { onOpened(manager) }
            }
        } else {
            onOpened(manager)
        }
    }
}
