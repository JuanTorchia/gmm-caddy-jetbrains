package net.gmmhub.caddy

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.vfs.VirtualFile

internal object CaddyFiles {
    fun isCaddyConfig(file: VirtualFile): Boolean =
        !file.isDirectory && file.isInLocalFileSystem && CaddyDetection.matchesByName(file.name)

    fun isCandidate(file: VirtualFile): Boolean = !file.isDirectory && CaddyDetection.matchesByName(file.name)

    fun nameBasedFileTypeName(file: VirtualFile): String =
        FileTypeManager.getInstance().getFileTypeByFileName(file.nameSequence).name
}

internal const val TEXTMATE_FILE_TYPE = "textmate"
