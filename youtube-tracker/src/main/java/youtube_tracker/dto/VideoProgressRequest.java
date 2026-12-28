
package youtube_tracker.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VideoProgressRequest {

    @NotNull(message = "Watched status is required")
    private Boolean watched;
}
