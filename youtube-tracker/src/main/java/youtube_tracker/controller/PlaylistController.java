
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
import org.springframework.web.bind.annotation.DeleteMapping;
import youtube_tracker.dto.PlaylistProgressResponse;
import youtube_tracker.dto.ResumeVideoResponse;
import youtube_tracker.dto.PagedPlaylistVideosResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;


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


    @GetMapping
    public ResponseEntity<List<PlaylistResponse>> getUserPlaylists(
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        List<PlaylistResponse> playlists =
                playlistService.getUserPlaylists(userId);

        return ResponseEntity.ok(playlists);
    }


    @GetMapping("/{playlistId}")
    public ResponseEntity<PlaylistDetailsResponse> getPlaylistDetails(
            @PathVariable Long playlistId,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        PlaylistDetailsResponse response =
                playlistService.getPlaylistDetails(
                        playlistId,
                        userId
                );

        return ResponseEntity.ok(response);
    }



    @DeleteMapping("/{playlistId}/videos/{videoId}")
    public ResponseEntity<Void> removeVideo(
            @PathVariable Long playlistId,
            @PathVariable Long videoId,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        playlistService.removeVideo(
                playlistId,
                videoId,
                userId
        );

        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{playlistId}")
    public ResponseEntity<Void> removePlaylist(
            @PathVariable Long playlistId,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        playlistService.removePlaylist(playlistId, userId);

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{playlistId}/progress")
    public ResponseEntity<PlaylistProgressResponse> getPlaylistProgress(
            @PathVariable Long playlistId,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        PlaylistProgressResponse response =
                playlistService.getPlaylistProgress(
                        playlistId,
                        userId
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{playlistId}/resume")
    public ResponseEntity<ResumeVideoResponse> getResumeVideo(
            @PathVariable Long playlistId,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        ResumeVideoResponse response =
                playlistService.getResumeVideo(playlistId, userId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{playlistId}/videos")
    public ResponseEntity<PagedPlaylistVideosResponse> getPlaylistVideos(
            @PathVariable Long playlistId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        PagedPlaylistVideosResponse response =
                playlistService.getPlaylistVideos(
                        playlistId,
                        userId,
                        page,
                        size
                );

        return ResponseEntity.ok(response);
    }
    @GetMapping("/{playlistId}/videos")
    public ResponseEntity<PagedPlaylistVideosResponse> getPlaylistVideos(
            @PathVariable Long playlistId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {

        Long userId = userService.getUserIdByEmail(
                authentication.getName()
        );

        PagedPlaylistVideosResponse response =
                playlistService.getPlaylistVideos(
                        playlistId,
                        userId,
                        page,
                        size
                );

        return ResponseEntity.ok(response);
    }
}
