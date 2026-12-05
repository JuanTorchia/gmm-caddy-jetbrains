package net.gmmhub.caddy

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.codeInsight.template.TemplateContextType

/** Live templates apply in every file recognized as caddy. */
class CaddyTemplateContextType : TemplateContextType("CADDYFILE") {
    override fun isInContext(templateActionContext: TemplateActionContext): Boolean =
        templateActionContext.file.originalFile.virtualFile?.let(CaddyFiles::isCaddyConfig) == true
}
