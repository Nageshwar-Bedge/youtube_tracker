package youtube_tracker.dto;

import youtube_tracker.dto.youtube.YouTubeVideoItemResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PlaylistData {

    private PlaylistPreviewResponse playlist;
    private List<YouTubeVideoItemResponse> videos;
}