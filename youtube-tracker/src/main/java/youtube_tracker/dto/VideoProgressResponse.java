
package youtube_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class VideoProgressResponse {

    private Long videoId;
    private Boolean watched;
    private LocalDateTime watchedAt;
}
