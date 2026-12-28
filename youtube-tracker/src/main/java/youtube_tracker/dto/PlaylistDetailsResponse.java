
package youtube_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PlaylistDetailsResponse {

    private Long id;
    private String youtubePlaylistId;
    private String title;
    private String description;
    private String thumbnailUrl;
    private Integer totalVideos;
    private List<VideoResponse> videos;
}
