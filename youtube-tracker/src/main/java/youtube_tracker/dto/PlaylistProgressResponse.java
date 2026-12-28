package youtube_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlaylistProgressResponse {

    private Long playlistId;

    private Integer totalVideos;

    private Integer removedVideos;

    private Integer visibleVideos;

    private Integer watchedVideos;

    private Integer remainingVideos;

    private Double completionPercentage;
}