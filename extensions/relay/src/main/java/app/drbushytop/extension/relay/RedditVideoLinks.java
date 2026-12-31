package app.drbushytop.extension.relay;

import android.app.Activity;
import android.content.Intent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import reddit.news.previews.RxBusPreviewIntent;

public final class RedditVideoLinks {
    private static final Pattern VIDEO = Pattern.compile(
            "(?i)https?://(?:(v(?:cf)?\\.redd\\.it)/|(?:www\\.)?reddit\\.com/video/)"
                    + "([a-z0-9]{1,64})/?(?:[?#].*)?");

    private RedditVideoLinks() {
    }

    /** The player expects the video root and appends DASHPlaylist.mpd itself. */
    static String videoUrl(String link) {
        if (link == null) return null;
        Matcher match = VIDEO.matcher(link);
        if (!match.matches()) return null;
        String host = match.group(1);
        return "https://" + (host == null ? "v.redd.it" : host) + "/" + match.group(2);
    }

    @SuppressWarnings("unused")
    public static boolean open(Activity activity) {
        Intent intent = activity.getIntent();
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) return false;
        String url = videoUrl(intent.getDataString());
        if (url == null) return false;

        // Same handoff as UrlLinkClickManager for a media link tapped inside Relay.
        Intent preview = new Intent().setClassName(activity, "reddit.news.previews.ActivityPreview");
        RxBusPreviewIntent.d().h(new RxBusPreviewIntent.Media(url));
        activity.startActivity(preview);
        return true;
    }
}
