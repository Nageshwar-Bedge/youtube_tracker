package youtube_tracker.util;



import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class YouTubeUrlParser {

    public String extractPlaylistId(String playlistUrl) {

        try {
            String playlistId = UriComponentsBuilder
                    .fromUriString(playlistUrl)
                    .build()
                    .getQueryParams()
                    .getFirst("list");

            if (playlistId == null || playlistId.isBlank()) {
                throw new IllegalArgumentException(
                        "Invalid YouTube playlist URL");
            }

            return playlistId;

        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid YouTube playlist URL");
        }
    }
}