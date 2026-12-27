package youtube_tracker.dto.youtube;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YouTubeVideoItemResponse {

    private YouTubeVideoSnippet snippet;

    private YouTubeVideoContentDetails contentDetails;
}
