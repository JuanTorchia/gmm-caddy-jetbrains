package net.gmmhub.caddy

import com.intellij.ide.BrowserUtil
import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Document
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileDocumentManagerListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectLocator
import java.time.Instant
import java.time.LocalDate

class RatingPromptState : BaseState() {
    var firstUseAt by property(0L)
    var lastUseDay by string()
    var useDays by property(0)
    var promptCount by property(0)
    var snoozedUntil by property(0L)
    var done by property(false)
}

/**
 * Counts days with a successful use of a Caddyfile and, rarely, asks for a Marketplace rating or a GitHub star.
 * No telemetry: the state stays in gmm-caddy.xml and the only network access is the browser opened by a click.
 */
@Service(Service.Level.APP)
@State(name = "CaddyRatingPrompt", storages = [Storage("gmm-caddy.xml")])
class CaddyRatingPrompt : SimplePersistentStateComponent<RatingPromptState>(RatingPromptState()) {
    private var isFirstSession: Boolean? = null
    private var promptedThisSession = false

    @Synchronized
    fun onSuccessfulUse(project: Project?) {
        val now = Instant.now()
        if (isFirstSession == null) isFirstSession = state.firstUseAt == 0L
        val updated = CaddyRatingPromptPolicy.recordUse(current(), now, LocalDate.now())
        store(updated)
        if (!CaddyRatingPromptPolicy.shouldPrompt(updated, isFirstSession == true, promptedThisSession, now)) return
        promptedThisSession = true
        show(project)
    }

    private fun show(project: Project?) {
        var answered = false
        val notification = CaddyNotifications.group().createNotification(
            "Is Caddyfile (GMM) useful to you? A rating or a GitHub star helps other developers find it.",
            NotificationType.INFORMATION,
        )
        fun respond(answer: RatingAnswer, url: String? = null) {
            answered = true
            answer(answer)
            notification.expire()
            url?.let(BrowserUtil::browse)
        }
        notification
            .addAction(NotificationAction.createSimple("Rate") { respond(RatingAnswer.RATE, CaddyLinks.REVIEWS) })
            .addAction(NotificationAction.createSimple("Star on GitHub") { respond(RatingAnswer.STAR, CaddyLinks.REPOSITORY) })
            .addAction(NotificationAction.createSimple("Later") { respond(RatingAnswer.LATER) })
            .addAction(NotificationAction.createSimple("Don't ask again") { respond(RatingAnswer.NEVER) })
            .whenExpired { if (!answered) answer(RatingAnswer.DISMISSED) }
        notification.notify(project)
    }

    @Synchronized
    fun answer(answer: RatingAnswer) {
        store(CaddyRatingPromptPolicy.applyAnswer(current(), answer, Instant.now()))
    }

    private fun current() = RatingState(
        firstUseAt = state.firstUseAt.takeIf { it > 0 }?.let(Instant::ofEpochMilli),
        lastUseDay = state.lastUseDay?.let(LocalDate::parse),
        useDays = state.useDays,
        promptCount = state.promptCount,
        snoozedUntil = state.snoozedUntil.takeIf { it > 0 }?.let(Instant::ofEpochMilli),
        done = state.done,
    )

    private fun store(value: RatingState) {
        state.firstUseAt = value.firstUseAt?.toEpochMilli() ?: 0L
        state.lastUseDay = value.lastUseDay?.toString()
        state.useDays = value.useDays
        state.promptCount = value.promptCount
        state.snoozedUntil = value.snoozedUntil?.toEpochMilli() ?: 0L
        state.done = value.done
    }

    companion object {
        fun getInstance(): CaddyRatingPrompt = service()
    }
}

/** Saving an edited Caddyfile counts as a use; IDE startup alone never does. */
class CaddyRatingSaveListener : FileDocumentManagerListener {
    override fun beforeDocumentSaving(document: Document) {
        val file = FileDocumentManager.getInstance().getFile(document) ?: return
        if (!CaddyFiles.isCaddyConfig(file)) return
        CaddyRatingPrompt.getInstance().onSuccessfulUse(ProjectLocator.getInstance().guessProjectForFile(file))
    }
}
