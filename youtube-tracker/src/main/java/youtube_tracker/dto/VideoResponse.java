
package youtube_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VideoResponse {

    private Long id;
    private String youtubeVideoId;
    private String title;
    private String thumbnailUrl;
    private Integer position;
    private Boolean watched;
    private Boolean removed;
}
