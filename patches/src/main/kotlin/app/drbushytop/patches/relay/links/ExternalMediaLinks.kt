package app.drbushytop.patches.relay.links

import app.drbushytop.patches.relay.Relay
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel

private const val MEDIA_LINKS = "Lapp/drbushytop/extension/relay/RedditMediaLinks;"
private const val PLAYER = "Lreddit/news/previews/ActivityPreview;"
private const val API = "Lreddit/news/oauth/reddit/RedditApi;"

private object PreviewApiFingerprint : Fingerprint(
    definingClass = "Lreddit/news/previews/ActivityPreview_MembersInjector;",
    returnType = "V",
    parameters = listOf(PLAYER, API),
)

private object PreviewBackFingerprint : Fingerprint(
    definingClass = PLAYER,
    name = "onBackPressed",
    returnType = "V",
    parameters = emptyList(),
)

private object CommentsUrlSetupFingerprint : Fingerprint(
    definingClass = "Lreddit/news/WebAndCommentsFragment;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Z"),
    strings = listOf("UrlSetup commentsOnly = "),
)

/** IntentFilterActivity#a routes external links, including the rewrite of v.redd.it to /video/. */
internal object ExternalLinkFingerprint : Fingerprint(
    definingClass = "Lreddit/news/IntentFilterActivity;",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("https://www.reddit.com/video/"),
)

// Each patch adds its own handler. Return to onCreate so it still finishes the routing activity.
internal fun MutableMethod.openExternalMediaWith(handler: String) {
    addInstructionsWithLabels(
        0,
        """
            invoke-static { p0 }, $MEDIA_LINKS->$handler(Landroid/app/Activity;)Z
            move-result v0
            if-eqz v0, :original
            return-void
        """,
        ExternalLabel("original", getInstruction(0)),
    )
}

// Install these hooks once even when both image and video links are enabled.
internal val mediaThreadPatch = bytecodePatch {
    extendWith(Relay.EXTENSION)
    execute {
        // Dagger hands the player its Reddit client when the activity starts.
        PreviewApiFingerprint.method.addInstruction(
            0, "invoke-static { p0, p1 }, $MEDIA_LINKS->lookup(Landroid/app/Activity;$API)V",
        )
        PreviewBackFingerprint.method.addInstruction(
            0, "invoke-static { p0 }, $MEDIA_LINKS->onBack(Landroid/app/Activity;)V",
        )
        // After downloading the post Relay calls URL setup again with commentsOnly=false.
        // Keep the comments visible when Back brought us here from an external preview.
        CommentsUrlSetupFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { p0 }, Landroidx/fragment/app/Fragment;->getArguments()Landroid/os/Bundle;
                    move-result-object v0
                    invoke-static { v0 }, $MEDIA_LINKS->isMediaThread(Landroid/os/Bundle;)Z
                    move-result v0
                    if-eqz v0, :original
                    const/4 p2, 0x1
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
