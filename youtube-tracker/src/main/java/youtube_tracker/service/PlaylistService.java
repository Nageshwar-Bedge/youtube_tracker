
package youtube_tracker.service;

import youtube_tracker.dto.PlaylistPreviewResponse;
import youtube_tracker.util.YouTubeUrlParser;

import youtube_tracker.repository.PlaylistRepository;
import youtube_tracker.repository.VideoRepository;
import youtube_tracker.repository.PlaylistVideoRepository;
import youtube_tracker.repository.UserPlaylistRepository;
import youtube_tracker.repository.UserRepository;

import org.springframework.stereotype.Service;
import youtube_tracker.entity.Playlist;

import youtube_tracker.dto.youtube.YouTubePlaylistResponse;
import youtube_tracker.dto.youtube.YouTubePlaylistItemResponse;
import youtube_tracker.dto.youtube.YouTubePlaylistSnippet;
import youtube_tracker.dto.youtube.YouTubeThumbnailDetails;
import youtube_tracker.dto.youtube.YouTubeThumbnail;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import youtube_tracker.entity.Video;
import youtube_tracker.entity.PlaylistVideo;

import youtube_tracker.dto.youtube.YouTubeVideoItemResponse;

import java.util.List;

import youtube_tracker.entity.User;
import youtube_tracker.entity.UserPlaylist;

import java.time.LocalDateTime;

@Service
public class PlaylistService {

    private final YouTubeService youTubeService;
    private final YouTubeUrlParser youTubeUrlParser;

    private final PlaylistRepository playlistRepository;
    private final VideoRepository videoRepository;
    private final PlaylistVideoRepository playlistVideoRepository;
    private final UserPlaylistRepository userPlaylistRepository;
    private final UserRepository userRepository;

    private final PlaylistPersistenceService playlistPersistenceService;

    public PlaylistService(
            YouTubeService youTubeService,
            YouTubeUrlParser youTubeUrlParser,
            PlaylistRepository playlistRepository,
            VideoRepository videoRepository,
            PlaylistVideoRepository playlistVideoRepository,
            UserPlaylistRepository userPlaylistRepository,
            UserRepository userRepository) {

        this.youTubeService = youTubeService;
        this.youTubeUrlParser = youTubeUrlParser;
        this.playlistRepository = playlistRepository;
        this.videoRepository = videoRepository;
        this.playlistVideoRepository = playlistVideoRepository;
        this.userPlaylistRepository = userPlaylistRepository;
        this.userRepository = userRepository;
        this.playlistPersistenceService = playlistPersistenceService;

    }

    public PlaylistPreviewResponse previewPlaylist(String playlistUrl) {

        String playlistId =
                youTubeUrlParser.extractPlaylistId(playlistUrl);

        var response =
                youTubeService.getPlaylistDetails(playlistId);

        if (response == null ||
                response.getItems() == null ||
                response.getItems().isEmpty()) {

            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "YouTube playlist not found"
            );
        }

        var item = response.getItems().get(0);
        var snippet = item.getSnippet();
        var contentDetails = item.getContentDetails();

        String thumbnailUrl = null;

        if (snippet != null &&
                snippet.getThumbnails() != null) {

            var thumbnails = snippet.getThumbnails();

            var thumbnail = thumbnails.getHigh() != null
                    ? thumbnails.getHigh()
                    : thumbnails.getMedium();

            if (thumbnail != null) {
                thumbnailUrl = thumbnail.getUrl();
            }
        }

        return new PlaylistPreviewResponse(
                item.getId(),
                snippet != null ? snippet.getTitle() : null,
                snippet != null ? snippet.getDescription() : null,
                thumbnailUrl,
                contentDetails != null
                        ? contentDetails.getItemCount()
                        : null
        );
    }

    // addPlaylist() will be added here.
    @Transactional
    public Playlist getOrCreatePlaylist(String playlistId) {

        // 1. Check whether playlist already exists
        return playlistRepository
                .findByYoutubePlaylistId(playlistId)
                .orElseGet(() -> {

                    // 2. Fetch playlist details from YouTube
                    YouTubePlaylistResponse response =
                            youTubeService.getPlaylistDetails(playlistId);

                    if (response == null ||
                            response.getItems() == null ||
                            response.getItems().isEmpty()) {

                        throw new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "YouTube playlist not found"
                        );
                    }

                    YouTubePlaylistItemResponse item =
                            response.getItems().get(0);

                    YouTubePlaylistSnippet snippet = item.getSnippet();

                    // 3. Create Playlist entity
                    Playlist playlist = new Playlist();

                    playlist.setYoutubePlaylistId(item.getId());
                    playlist.setTitle(snippet.getTitle());
                    playlist.setDescription(snippet.getDescription());

                    // 4. Extract thumbnail
                    if (snippet.getThumbnails() != null) {

                        YouTubeThumbnailDetails thumbnails =
                                snippet.getThumbnails();

                        YouTubeThumbnail thumbnail =
                                thumbnails.getHigh() != null
                                        ? thumbnails.getHigh()
                                        : thumbnails.getMedium();

                        if (thumbnail != null) {
                            playlist.setThumbnailUrl(thumbnail.getUrl());
                        }
                    }

                    // 5. Set total videos
                    if (item.getContentDetails() != null) {
                        playlist.setTotalVideos(
                                item.getContentDetails().getItemCount()
                        );
                    }

                    // 6. Save playlist in MySQL
                    return playlistRepository.save(playlist);
                });
    }

    @Transactional
    public void savePlaylistVideos(
            Playlist playlist,
            List<YouTubeVideoItemResponse> youtubeVideos) {

        for (YouTubeVideoItemResponse item : youtubeVideos) {

            // 1. Extract YouTube video ID
            String youtubeVideoId =
                    item.getContentDetails().getVideoId();

            // 2. Find existing video or create a new one
            Video video = videoRepository
                    .findByYoutubeVideoId(youtubeVideoId)
                    .orElseGet(() -> {

                        Video newVideo = new Video();

                        newVideo.setYoutubeVideoId(youtubeVideoId);
                        newVideo.setTitle(item.getSnippet().getTitle());

                        if (item.getSnippet().getThumbnails() != null) {

                            var thumbnails =
                                    item.getSnippet().getThumbnails();

                            var thumbnail = thumbnails.getHigh() != null
                                    ? thumbnails.getHigh()
                                    : thumbnails.getMedium();

                            if (thumbnail != null) {
                                newVideo.setThumbnailUrl(thumbnail.getUrl());
                            }
                        }

                        return videoRepository.save(newVideo);
                    });

            // 3. Create playlist-video relationship
            PlaylistVideo playlistVideo = new PlaylistVideo();

            playlistVideo.setPlaylist(playlist);
            playlistVideo.setVideo(video);
            playlistVideo.setPosition(item.getSnippet().getPosition());

            // 4. Save relationship
            playlistVideoRepository.save(playlistVideo);
        }
    }
    @Transactional
    public void addUserPlaylist(Long userId, Playlist playlist) {

        // 1. Check existing subscription
        UserPlaylist userPlaylist = userPlaylistRepository
                .findByUser_IdAndPlaylist_Id(userId, playlist.getId())
                .orElse(null);

        // 2. Prevent duplicate active subscription
        if (userPlaylist != null && Boolean.TRUE.equals(userPlaylist.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already added this playlist"
            );
        }

        // 3. Find user if subscription doesn't exist
        if (userPlaylist == null) {

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "User not found"
                    ));

            userPlaylist = new UserPlaylist();
            userPlaylist.setUser(user);
            userPlaylist.setPlaylist(playlist);
        }

        // 4. Activate subscription
        userPlaylist.setActive(true);
        userPlaylist.setAddedAt(LocalDateTime.now());

        // 5. Save subscription
        userPlaylistRepository.save(userPlaylist);
    }
    public PlaylistPreviewResponse addPlaylist(
            String playlistUrl, Long userId) {

        // 1. Extract playlist ID
        String playlistId =
                youTubeUrlParser.extractPlaylistId(playlistUrl);

        // 2. Get existing playlist or create a new one
        Playlist playlist = getOrCreatePlaylist(playlistId);

        // 3. Fetch and save videos only for a new playlist
        // This check will be handled using a playlist existence
        // check before creation in our refined implementation.

        // 4. Create user subscription
        addUserPlaylist(userId, playlist);

        // 5. Return playlist details
        return new PlaylistPreviewResponse(
                playlist.getYoutubePlaylistId(),
                playlist.getTitle(),
                playlist.getDescription(),
                playlist.getThumbnailUrl(),
                playlist.getTotalVideos()
        );
    }

    public PlaylistData fetchPlaylistData(String playlistId) {

        // Fetch playlist metadata
        PlaylistPreviewResponse playlist =
                fetchPlaylistPreview(playlistId);

        // Fetch all playlist videos
        List<YouTubeVideoItemResponse> videos =
                youTubeService.getAllPlaylistVideos(playlistId);

        return new PlaylistData(playlist, videos);
    }
}
