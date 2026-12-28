package youtube_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResumeVideoResponse {

    private Long videoId;

    private String youtubeVideoId;

    private String title;

    private String thumbnailUrl;

    private Integer position;

    private String youtubeUrl;
}