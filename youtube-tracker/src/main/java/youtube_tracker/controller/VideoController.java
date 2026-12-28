
package youtube_tracker.controller;

import youtube_tracker.dto.VideoProgressRequest;
import youtube_tracker.dto.VideoProgressResponse;
import youtube_tracker.service.PlaylistService;
import youtube_tracker.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final PlaylistService playlistService;
    private final UserService userService;

    public VideoController(
            PlaylistService playlistService,
            UserService userService) {

        this.playlistService = playlistService;
        this.userService = userService;
    }

    @PatchMapping("/{videoId}/progress")
    public ResponseEntity<VideoProgressResponse> updateProgress(
            @PathVariable Long videoId,
            @Valid @RequestBody VideoProgressRequest request,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        VideoProgressResponse response =
                playlistService.updateVideoProgress(
                        videoId,
                        userId,
                        request.getWatched()
                );

        return ResponseEntity.ok(response);
    }
}
