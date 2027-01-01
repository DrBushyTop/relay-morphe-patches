package app.drbushytop.patches.relay.links

import app.drbushytop.patches.relay.Relay
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val openRedditVideoLinksPatch = bytecodePatch(
    name = "Open Reddit video links in the player",
    description = "Opens v.redd.it and reddit.com/video links from other apps in Relay's video player. " +
        "When Relay finds the original post, pressing Back opens its comments.",
    default = true,
) {
    compatibleWith(*Relay.compatibility)
    dependsOn(mediaThreadPatch)

    execute {
        ExternalLinkFingerprint.method.openExternalMediaWith("openVideo")
    }
}
