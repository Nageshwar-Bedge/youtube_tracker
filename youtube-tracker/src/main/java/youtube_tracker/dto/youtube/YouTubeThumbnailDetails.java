package youtube_tracker.dto.youtube;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YouTubeThumbnailDetails {

    private YouTubeThumbnail medium;

    private YouTubeThumbnail high;

    private YouTubeThumbnail standard;
}