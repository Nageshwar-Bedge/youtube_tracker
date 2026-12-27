package youtube_tracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlaylistRequest {

    @NotBlank(message = "Playlist URL is required")
    @Pattern(
            regexp = "^https?://.*$",
            message = "Enter a valid URL"
    )
    private String playlistUrl;
}