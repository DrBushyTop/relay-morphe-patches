package app.drbushytop.extension.relay;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class RedditVideoLinksTest {
    @Test
    public void directLinkAndRedditRedirectOpenTheSameVideo() {
        String video = "https://v.redd.it/sqnrt52csvai1";
        assertEquals(video, RedditVideoLinks.videoUrl(video));
        assertEquals(video, RedditVideoLinks.videoUrl("https://www.reddit.com/video/sqnrt52csvai1"));
        assertEquals(video, RedditVideoLinks.videoUrl("https://reddit.com/video/sqnrt52csvai1/?share_id=x#t"));
        assertEquals("https://vcf.redd.it/aB12", RedditVideoLinks.videoUrl("http://vcf.redd.it/aB12/"));
    }

    @Test
    public void leavesOtherRoutesToRelay() {
        for (String link : new String[] {
                null, "", "https://v.redd.it/", "https://www.reddit.com/video/",
                "https://redd.it/abc", "https://www.reddit.com/r/video/comments/abc",
                "https://www.reddit.com/r/test/s/abc", "https://www.reddit.com/link/abc/video/def/player",
                "https://v.redd.it/abc/DASH_720.mp4", "https://v.redd.it/abc%2Fdef",
                "https://v.redd.it.example.com/abc", "https://v.redd.it@evil.example/abc",
                "https://evil.example/?url=https://v.redd.it/abc", "ftp://v.redd.it/abc"
        }) {
            assertNull(link, RedditVideoLinks.videoUrl(link));
        }
    }
}
