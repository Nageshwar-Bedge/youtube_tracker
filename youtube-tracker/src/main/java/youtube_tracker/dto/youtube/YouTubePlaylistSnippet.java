package youtube_tracker.dto.youtube;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YouTubePlaylistSnippet {

    private String title;

    private String description;

    private YouTubeThumbnailDetails thumbnails;
}