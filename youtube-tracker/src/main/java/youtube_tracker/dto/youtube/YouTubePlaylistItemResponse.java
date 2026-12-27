package youtube_tracker.dto.youtube;



import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YouTubePlaylistItemResponse {

    private String id;

    private YouTubePlaylistSnippet snippet;

    private YouTubePlaylistContentDetails contentDetails;
}