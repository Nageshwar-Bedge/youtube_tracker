package youtube_tracker.service;

import youtube_tracker.dto.PlaylistData;
import youtube_tracker.dto.PlaylistPreviewResponse;
import youtube_tracker.dto.youtube.YouTubeVideoItemResponse;

import youtube_tracker.entity.Playlist;
import youtube_tracker.entity.Video;
import youtube_tracker.entity.PlaylistVideo;
import youtube_tracker.entity.User;
import youtube_tracker.entity.UserPlaylist;

import youtube_tracker.repository.PlaylistRepository;
import youtube_tracker.repository.VideoRepository;
import youtube_tracker.repository.PlaylistVideoRepository;
import youtube_tracker.repository.UserPlaylistRepository;
import youtube_tracker.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class PlaylistPersistenceService {

    private final PlaylistRepository playlistRepository;
    private final VideoRepository videoRepository;
    private final PlaylistVideoRepository playlistVideoRepository;
    private final UserPlaylistRepository userPlaylistRepository;
    private final UserRepository userRepository;

    public PlaylistPersistenceService(
            PlaylistRepository playlistRepository,
            VideoRepository videoRepository,
            PlaylistVideoRepository playlistVideoRepository,
            UserPlaylistRepository userPlaylistRepository,
            UserRepository userRepository,
            PlaylistPersistenceService playlistPersistenceService) {

        this.playlistRepository = playlistRepository;
        this.videoRepository = videoRepository;
        this.playlistVideoRepository = playlistVideoRepository;
        this.userPlaylistRepository = userPlaylistRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PlaylistPreviewResponse saveNewPlaylistAndSubscribe(
            PlaylistData data, Long userId) {

        // 1. Get playlist metadata
        PlaylistPreviewResponse preview = data.getPlaylist();

        // 2. Create Playlist entity
        Playlist playlist = new Playlist();

        playlist.setYoutubePlaylistId(
                preview.getYoutubePlaylistId());

        playlist.setTitle(preview.getTitle());
        playlist.setDescription(preview.getDescription());
        playlist.setThumbnailUrl(preview.getThumbnailUrl());
        playlist.setTotalVideos(preview.getTotalVideos());

        // 3. Save playlist
        playlist = playlistRepository.save(playlist);

        // 4. Save videos and their playlist relationships
        for (YouTubeVideoItemResponse item : data.getVideos()) {

            if (item.getSnippet() == null ||
                    item.getSnippet().getResourceId() == null ||
                    item.getSnippet().getResourceId().getVideoId() == null) {
                continue;
            }

            String youtubeVideoId =
                    item.getSnippet().getResourceId().getVideoId();

            // Find existing video or create a new one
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
                                newVideo.setThumbnailUrl(
                                        thumbnail.getUrl());
                            }
                        }

                        return videoRepository.save(newVideo);
                    });

            // Create playlist-video relationship
            PlaylistVideo playlistVideo = new PlaylistVideo();

            playlistVideo.setPlaylist(playlist);
            playlistVideo.setVideo(video);
            playlistVideo.setPosition(
                    item.getSnippet().getPosition());

            playlistVideoRepository.save(playlistVideo);
        }

        // 5. Create user subscription
        createSubscription(userId, playlist);

        // 6. Return response
        return preview;
    }

    @Transactional
    public PlaylistPreviewResponse subscribeToExistingPlaylist(
            Long playlistId, Long userId) {

        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Playlist not found"));

        createSubscription(userId, playlist);

        return new PlaylistPreviewResponse(
                playlist.getYoutubePlaylistId(),
                playlist.getTitle(),
                playlist.getDescription(),
                playlist.getThumbnailUrl(),
                playlist.getTotalVideos());
    }

    private void createSubscription(Long userId, Playlist playlist) {

        UserPlaylist userPlaylist = userPlaylistRepository
                .findByUser_IdAndPlaylist_Id(userId, playlist.getId())
                .orElse(null);

        if (userPlaylist != null &&
                Boolean.TRUE.equals(userPlaylist.getActive())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already added this playlist");
        }

        if (userPlaylist == null) {

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "User not found"));

            userPlaylist = new UserPlaylist();
            userPlaylist.setUser(user);
            userPlaylist.setPlaylist(playlist);
        }

        userPlaylist.setActive(true);
        userPlaylist.setAddedAt(LocalDateTime.now());

        userPlaylistRepository.save(userPlaylist);
    }
    public PlaylistPreviewResponse addPlaylist(
            String playlistUrl, Long userId) {

        // 1. Extract playlist ID
        String playlistId =
                youTubeUrlParser.extractPlaylistId(playlistUrl);

        // 2. Check whether playlist already exists
        var existingPlaylist =
                playlistRepository.findByYoutubePlaylistId(playlistId);

        // 3. If playlist exists, subscribe the user
        if (existingPlaylist.isPresent()) {

            return playlistPersistenceService
                    .subscribeToExistingPlaylist(
                            existingPlaylist.get().getId(),
                            userId);
        }

        // 4. Fetch playlist metadata
        PlaylistPreviewResponse preview =
                fetchPlaylistPreview(playlistId);

        // 5. Fetch all playlist videos
        var videos =
                youTubeService.getAllPlaylistVideos(playlistId);

        // 6. Group the YouTube data
        PlaylistData data = new PlaylistData(preview, videos);

        // 7. Save everything in one transaction
        return playlistPersistenceService
                .saveNewPlaylistAndSubscribe(data, userId);
    }

}