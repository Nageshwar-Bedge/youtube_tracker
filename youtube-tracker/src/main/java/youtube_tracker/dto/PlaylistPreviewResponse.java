package youtube_tracker.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlaylistPreviewResponse {

    private String youtubePlaylistId;
    private String title;
    private String description;
    private String thumbnailUrl;
    private Integer totalVideos;
}