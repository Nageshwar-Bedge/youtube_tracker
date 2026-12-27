
package youtube_tracker.controller;

import youtube_tracker.dto.PlaylistRequest;
import youtube_tracker.dto.PlaylistPreviewResponse;
import youtube_tracker.service.PlaylistService;
import youtube_tracker.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;
    private final UserService userService;

    public PlaylistController(
            PlaylistService playlistService,
            UserService userService) {
        this.playlistService = playlistService;
        this.userService = userService;
    }

    @PostMapping("/preview")
    public ResponseEntity<PlaylistPreviewResponse> previewPlaylist(
            @Valid @RequestBody PlaylistRequest request) {

        PlaylistPreviewResponse response =
                playlistService.previewPlaylist(
                        request.getPlaylistUrl()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<PlaylistPreviewResponse> addPlaylist(
            @Valid @RequestBody PlaylistRequest request,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        PlaylistPreviewResponse response =
                playlistService.addPlaylist(
                        request.getPlaylistUrl(),
                        userId
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}
