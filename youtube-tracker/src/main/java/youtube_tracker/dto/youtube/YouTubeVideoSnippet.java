package youtube_tracker.dto.youtube;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YouTubeVideoSnippet {

    private String title;

    private Integer position;

    private YouTubeThumbnailDetails thumbnails;

    private YouTubeVideoResource resourceId;
}