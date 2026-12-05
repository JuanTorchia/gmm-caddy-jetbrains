package net.gmmhub.caddy

import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.fileTypes.impl.FileTypeOverrider
import com.intellij.openapi.vfs.VirtualFile

/** Ensures every Caddyfile name uses the TextMate file type, even when another generic mapping wins. */
class CaddyFileTypeOverrider : FileTypeOverrider {
    override fun getOverriddenFileType(file: VirtualFile): FileType? {
        if (!CaddyFiles.isCandidate(file) || CaddyFiles.nameBasedFileTypeName(file) == TEXTMATE_FILE_TYPE) return null
        return FileTypeManager.getInstance().findFileTypeByName(TEXTMATE_FILE_TYPE)
    }
}
