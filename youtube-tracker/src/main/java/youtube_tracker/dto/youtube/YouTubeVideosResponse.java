package youtube_tracker.dto.youtube;



import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class YouTubeVideosResponse {

    private List<YouTubeVideoItemResponse> items;

    private String nextPageToken;
}