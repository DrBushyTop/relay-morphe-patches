package app.drbushytop.patches.relay.links

import app.drbushytop.patches.relay.Relay
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

private const val VIDEO_LINKS = "Lapp/drbushytop/extension/relay/RedditVideoLinks;"

/** IntentFilterActivity#a rewrites v.redd.it links to a Reddit page and opens WebAndComments. */
internal object ExternalLinkFingerprint : Fingerprint(
    definingClass = "Lreddit/news/IntentFilterActivity;",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("https://www.reddit.com/video/"),
)

@Suppress("unused")
val openRedditVideoLinksPatch = bytecodePatch(
    name = "Open Reddit video links in the player",
    description = "Opens v.redd.it and reddit.com/video links from other apps in Relay's video player. " +
        "Reddit can block the page Relay tries to load, leaving an empty comments screen.",
    default = true,
) {
    compatibleWith(*Relay.compatibility)
    extendWith(Relay.EXTENSION)

    execute {
        // Return to onCreate so it still finishes the invisible routing activity.
        ExternalLinkFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $VIDEO_LINKS->open(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
