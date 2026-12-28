
package youtube_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlaylistResponse {

    private Long id;
    private String youtubePlaylistId;
    private String title;
    private String description;
    private String thumbnailUrl;
    private Integer totalVideos;
}
