
package youtube_tracker.service;

import youtube_tracker.dto.PlaylistPreviewResponse;
import youtube_tracker.dto.PlaylistData;
import youtube_tracker.dto.PlaylistResponse;
import youtube_tracker.dto.PlaylistDetailsResponse;
import youtube_tracker.dto.PlaylistProgressResponse;
import youtube_tracker.dto.VideoResponse;
import youtube_tracker.dto.VideoProgressResponse;
import youtube_tracker.dto.ResumeVideoResponse;

import youtube_tracker.dto.youtube.YouTubePlaylistResponse;
import youtube_tracker.dto.youtube.YouTubePlaylistItemResponse;
import youtube_tracker.dto.youtube.YouTubePlaylistSnippet;
import youtube_tracker.dto.youtube.YouTubeThumbnailDetails;
import youtube_tracker.dto.youtube.YouTubeThumbnail;
import youtube_tracker.dto.youtube.YouTubeVideoItemResponse;

import youtube_tracker.entity.Playlist;
import youtube_tracker.entity.PlaylistVideo;
import youtube_tracker.entity.Video;
import youtube_tracker.entity.User;
import youtube_tracker.entity.UserPlaylist;
import youtube_tracker.entity.UserVideoProgress;

import youtube_tracker.repository.PlaylistRepository;
import youtube_tracker.repository.VideoRepository;
import youtube_tracker.repository.PlaylistVideoRepository;
import youtube_tracker.repository.UserPlaylistRepository;
import youtube_tracker.repository.UserRepository;
import youtube_tracker.repository.UserVideoProgressRepository;

import youtube_tracker.util.YouTubeUrlParser;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.Collections;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;


@Service
public class PlaylistService {

    private final YouTubeService youTubeService;
    private final YouTubeUrlParser youTubeUrlParser;

    private final PlaylistRepository playlistRepository;
    private final VideoRepository videoRepository;
    private final PlaylistVideoRepository playlistVideoRepository;
    private final UserPlaylistRepository userPlaylistRepository;
    private final UserRepository userRepository;
    private final UserVideoProgressRepository userVideoProgressRepository;

    private final PlaylistPersistenceService playlistPersistenceService;

    public PlaylistService(
            YouTubeService youTubeService,
            YouTubeUrlParser youTubeUrlParser,
            PlaylistRepository playlistRepository,
            VideoRepository videoRepository,
            PlaylistVideoRepository playlistVideoRepository,
            UserPlaylistRepository userPlaylistRepository,
            UserRepository userRepository,
            UserVideoProgressRepository userVideoProgressRepository,
            PlaylistPersistenceService playlistPersistenceService) {

        this.youTubeService = youTubeService;
        this.youTubeUrlParser = youTubeUrlParser;
        this.playlistRepository = playlistRepository;
        this.videoRepository = videoRepository;
        this.playlistVideoRepository = playlistVideoRepository;
        this.userPlaylistRepository = userPlaylistRepository;
        this.userRepository = userRepository;
        this.userVideoProgressRepository = userVideoProgressRepository;
        this.playlistPersistenceService = playlistPersistenceService;
    }

    // -----------------------------------------
    // 1. Preview Playlist
    // -----------------------------------------

    public PlaylistPreviewResponse previewPlaylist(String playlistUrl) {

        String playlistId =
                youTubeUrlParser.extractPlaylistId(playlistUrl);

        return fetchPlaylistPreview(playlistId);
    }

    private PlaylistPreviewResponse fetchPlaylistPreview(String playlistId) {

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

        String thumbnailUrl = null;

        if (snippet != null && snippet.getThumbnails() != null) {

            YouTubeThumbnailDetails thumbnails =
                    snippet.getThumbnails();

            YouTubeThumbnail thumbnail =
                    thumbnails.getHigh() != null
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
                item.getContentDetails() != null
                        ? item.getContentDetails().getItemCount()
                        : null
        );
    }

    // -----------------------------------------
    // 2. Fetch Playlist Data from YouTube
    // -----------------------------------------

    public PlaylistData fetchPlaylistData(String playlistId) {

        PlaylistPreviewResponse playlistPreview =
                fetchPlaylistPreview(playlistId);

        List<YouTubeVideoItemResponse> videos =
                youTubeService.getAllPlaylistVideos(playlistId);

        return new PlaylistData(playlistPreview, videos);
    }

    // -----------------------------------------
    // 3. Add Playlist
    // -----------------------------------------

    public PlaylistPreviewResponse addPlaylist(
            String playlistUrl,
            Long userId) {

        String playlistId =
                youTubeUrlParser.extractPlaylistId(playlistUrl);

        Optional<Playlist> existingPlaylist =
                playlistRepository.findByYoutubePlaylistId(playlistId);

        // Playlist already exists in database
        if (existingPlaylist.isPresent()) {

            Playlist playlist = existingPlaylist.get();

            playlistPersistenceService.subscribeToExistingPlaylist(
                    playlist.getId(),
                    userId
            );

            return new PlaylistPreviewResponse(
                    playlist.getYoutubePlaylistId(),
                    playlist.getTitle(),
                    playlist.getDescription(),
                    playlist.getThumbnailUrl(),
                    playlist.getTotalVideos()
            );
        }

        // New playlist: fetch YouTube data outside the DB transaction
        PlaylistData playlistData =
                fetchPlaylistData(playlistId);

        // Save playlist, videos and user subscription
        playlistPersistenceService.saveNewPlaylistAndSubscribe(
                playlistData,
                userId
        );

        return playlistData.getPlaylistPreview();
    }

    // -----------------------------------------
    // 4. Get All Playlists for Logged-in User
    // -----------------------------------------

    @Transactional(readOnly = true)
    public List<PlaylistResponse> getUserPlaylists(Long userId) {

        List<UserPlaylist> userPlaylists =
                userPlaylistRepository.findByUser_IdAndActiveTrue(userId);

        return userPlaylists.stream()
                .map(userPlaylist -> {

                    Playlist playlist = userPlaylist.getPlaylist();

                    return new PlaylistResponse(
                            playlist.getId(),
                            playlist.getYoutubePlaylistId(),
                            playlist.getTitle(),
                            playlist.getDescription(),
                            playlist.getThumbnailUrl(),
                            playlist.getTotalVideos()
                    );
                })
                .toList();
    }

    // -----------------------------------------
    // 5. Get Playlist Details with Videos
    // -----------------------------------------

    @Transactional(readOnly = true)
    public PlaylistDetailsResponse getPlaylistDetails(
            Long playlistId,
            Long userId) {

        verifyActiveSubscription(userId, playlistId);

        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Playlist not found"
                ));

        List<PlaylistVideo> playlistVideos =
                playlistVideoRepository
                        .findByPlaylist_IdOrderByPositionAsc(playlistId);

        Map<Long, UserVideoProgress> progressMap =
                getProgressMap(userId, playlistVideos);

        List<VideoResponse> videos = playlistVideos.stream()
                .map(playlistVideo -> {

                    Video video = playlistVideo.getVideo();

                    UserVideoProgress progress =
                            progressMap.get(video.getId());

                    boolean watched = progress != null &&
                            Boolean.TRUE.equals(progress.getWatched());

                    boolean removed = progress != null &&
                            Boolean.TRUE.equals(progress.getRemoved());

                    return new VideoResponse(
                            video.getId(),
                            video.getYoutubeVideoId(),
                            video.getTitle(),
                            video.getThumbnailUrl(),
                            playlistVideo.getPosition(),
                            watched,
                            removed
                    );
                })
                .filter(video -> !Boolean.TRUE.equals(video.getRemoved()))
                .toList();

        return new PlaylistDetailsResponse(
                playlist.getId(),
                playlist.getYoutubePlaylistId(),
                playlist.getTitle(),
                playlist.getDescription(),
                playlist.getThumbnailUrl(),
                playlist.getTotalVideos(),
                videos
        );
    }

    // -----------------------------------------
    // 6. Mark Video as Watched / Unwatched
    // -----------------------------------------

    @Transactional
    public VideoProgressResponse updateVideoProgress(
            Long videoId,
            Long userId,
            Boolean watched) {

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Video not found"
                ));

        UserVideoProgress progress =
                userVideoProgressRepository
                        .findByUser_IdAndVideo_Id(userId, videoId)
                        .orElseGet(() -> {

                            User user = userRepository.findById(userId)
                                    .orElseThrow(() ->
                                            new ResponseStatusException(
                                                    HttpStatus.NOT_FOUND,
                                                    "User not found"
                                            ));

                            UserVideoProgress newProgress =
                                    new UserVideoProgress();

                            newProgress.setUser(user);
                            newProgress.setVideo(video);
                            newProgress.setRemoved(false);

                            return newProgress;
                        });

        progress.setWatched(watched);

        progress.setWatchedAt(
                Boolean.TRUE.equals(watched)
                        ? LocalDateTime.now()
                        : null
        );

        UserVideoProgress savedProgress =
                userVideoProgressRepository.save(progress);

        return new VideoProgressResponse(
                videoId,
                savedProgress.getWatched(),
                savedProgress.getWatchedAt()
        );
    }

    // -----------------------------------------
    // 7. Remove Individual Video
    // -----------------------------------------

    @Transactional
    public void removeVideo(
            Long playlistId,
            Long videoId,
            Long userId) {

        verifyActiveSubscription(userId, playlistId);

        boolean videoExists =
                playlistVideoRepository
                        .existsByPlaylistIdAndVideoId(playlistId, videoId);

        if (!videoExists) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Video not found in this playlist"
            );
        }

        UserVideoProgress progress =
                userVideoProgressRepository
                        .findByUser_IdAndVideo_Id(userId, videoId)
                        .orElseGet(() -> {

                            User user = userRepository.findById(userId)
                                    .orElseThrow(() ->
                                            new ResponseStatusException(
                                                    HttpStatus.NOT_FOUND,
                                                    "User not found"
                                            ));

                            Video video = videoRepository.findById(videoId)
                                    .orElseThrow(() ->
                                            new ResponseStatusException(
                                                    HttpStatus.NOT_FOUND,
                                                    "Video not found"
                                            ));

                            UserVideoProgress newProgress =
                                    new UserVideoProgress();

                            newProgress.setUser(user);
                            newProgress.setVideo(video);
                            newProgress.setWatched(false);

                            return newProgress;
                        });

        progress.setRemoved(true);

        userVideoProgressRepository.save(progress);
    }

    // -----------------------------------------
    // 8. Remove Playlist from User Dashboard
    // -----------------------------------------

    @Transactional
    public void removePlaylist(Long playlistId, Long userId) {

        UserPlaylist userPlaylist =
                userPlaylistRepository
                        .findByUser_IdAndPlaylist_Id(userId, playlistId)
                        .filter(subscription ->
                                Boolean.TRUE.equals(subscription.getActive()))
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Playlist not found in your dashboard"
                        ));

        userPlaylist.setActive(false);

        userPlaylistRepository.save(userPlaylist);
    }

    // -----------------------------------------
    // 9. Calculate Playlist Progress
    // -----------------------------------------

    @Transactional(readOnly = true)
    public PlaylistProgressResponse getPlaylistProgress(
            Long playlistId,
            Long userId) {

        verifyActiveSubscription(userId, playlistId);

        List<PlaylistVideo> playlistVideos =
                playlistVideoRepository
                        .findByPlaylist_IdOrderByPositionAsc(playlistId);

        Map<Long, UserVideoProgress> progressMap =
                getProgressMap(userId, playlistVideos);

        int totalVideos = playlistVideos.size();
        int removedVideos = 0;
        int watchedVideos = 0;

        for (PlaylistVideo playlistVideo : playlistVideos) {

            UserVideoProgress progress =
                    progressMap.get(playlistVideo.getVideo().getId());

            if (progress == null) {
                continue;
            }

            if (Boolean.TRUE.equals(progress.getRemoved())) {
                removedVideos++;
                continue;
            }

            if (Boolean.TRUE.equals(progress.getWatched())) {
                watchedVideos++;
            }
        }

        int visibleVideos = totalVideos - removedVideos;

        int remainingVideos = visibleVideos - watchedVideos;

        double completionPercentage = visibleVideos == 0
                ? 0.0
                : (watchedVideos * 100.0) / visibleVideos;

        completionPercentage =
                Math.round(completionPercentage * 100.0) / 100.0;

        return new PlaylistProgressResponse(
                playlistId,
                totalVideos,
                removedVideos,
                visibleVideos,
                watchedVideos,
                remainingVideos,
                completionPercentage
        );
    }

    // -----------------------------------------
    // 10. Resume from First Unwatched Video
    // -----------------------------------------

    @Transactional(readOnly = true)
    public ResumeVideoResponse getResumeVideo(
            Long playlistId,
            Long userId) {

        verifyActiveSubscription(userId, playlistId);

        List<PlaylistVideo> playlistVideos =
                playlistVideoRepository
                        .findByPlaylist_IdOrderByPositionAsc(playlistId);

        Map<Long, UserVideoProgress> progressMap =
                getProgressMap(userId, playlistVideos);

        for (PlaylistVideo playlistVideo : playlistVideos) {

            Video video = playlistVideo.getVideo();

            UserVideoProgress progress =
                    progressMap.get(video.getId());

            if (progress != null &&
                    (Boolean.TRUE.equals(progress.getRemoved()) ||
                            Boolean.TRUE.equals(progress.getWatched()))) {
                continue;
            }

            return new ResumeVideoResponse(
                    video.getId(),
                    video.getYoutubeVideoId(),
                    video.getTitle(),
                    video.getThumbnailUrl(),
                    playlistVideo.getPosition(),
                    "https://www.youtube.com/watch?v="
                            + video.getYoutubeVideoId()
            );
        }

        return null;
    }

    // -----------------------------------------
    // 11. Reusable Progress Map (Part 32)
    // -----------------------------------------

    private Map<Long, UserVideoProgress> getProgressMap(
            Long userId,
            List<PlaylistVideo> playlistVideos) {

        List<Long> videoIds = playlistVideos.stream()
                .map(playlistVideo -> playlistVideo.getVideo().getId())
                .distinct()
                .toList();

        if (videoIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<UserVideoProgress> progressList =
                userVideoProgressRepository
                        .findByUser_IdAndVideo_IdIn(userId, videoIds);

        return progressList.stream()
                .collect(Collectors.toMap(
                        progress -> progress.getVideo().getId(),
                        progress -> progress
                ));
    }

    // -----------------------------------------
    // 12. Verify User Playlist Subscription
    // -----------------------------------------

    private void verifyActiveSubscription(
            Long userId,
            Long playlistId) {

        userPlaylistRepository
                .findByUser_IdAndPlaylist_Id(userId, playlistId)
                .filter(subscription ->
                        Boolean.TRUE.equals(subscription.getActive()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Playlist not found in your dashboard"
                ));
    }

    @Transactional(readOnly = true)
    public PagedPlaylistVideosResponse getPlaylistVideos(
            Long playlistId,
            Long userId,
            int page,
            int size) {

        verifyActiveSubscription(userId, playlistId);

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or page size"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("position").ascending()
        );

        Page<PlaylistVideo> playlistPage =
                playlistVideoRepository.findByPlaylist_Id(
                        playlistId,
                        pageable
                );

        List<PlaylistVideo> playlistVideos =
                playlistPage.getContent();

        Map<Long, UserVideoProgress> progressMap =
                getProgressMap(userId, playlistVideos);

        List<VideoResponse> videos = playlistVideos.stream()
                .map(playlistVideo -> {

                    Video video = playlistVideo.getVideo();

                    UserVideoProgress progress =
                            progressMap.get(video.getId());

                    boolean watched = progress != null &&
                            Boolean.TRUE.equals(progress.getWatched());

                    boolean removed = progress != null &&
                            Boolean.TRUE.equals(progress.getRemoved());

                    return new VideoResponse(
                            video.getId(),
                            video.getYoutubeVideoId(),
                            video.getTitle(),
                            video.getThumbnailUrl(),
                            playlistVideo.getPosition(),
                            watched,
                            removed
                    );
                })
                .filter(video -> !Boolean.TRUE.equals(video.getRemoved()))
                .toList();

        return new PagedPlaylistVideosResponse(
                videos,
                playlistPage.getNumber(),
                playlistPage.getTotalPages(),
                playlistPage.getTotalElements(),
                playlistPage.getSize(),
                playlistPage.hasNext(),
                playlistPage.hasPrevious()
        );
    }
    @Transactional(readOnly = true)
    public PagedPlaylistVideosResponse getPlaylistVideos(
            Long playlistId,
            Long userId,
            int page,
            int size
    ) {

        verifyActiveSubscription(playlistId, userId);

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("position").ascending()
        );

        Page<PlaylistVideo> videoPage =
                playlistVideoRepository.findByPlaylist_Id(
                        playlistId,
                        pageable
                );

        List<PlaylistVideo> playlistVideos = videoPage.getContent();

        Map<Long, UserVideoProgress> progressMap =
                getProgressMap(userId, playlistVideos);

        List<VideoResponse> videos = playlistVideos.stream()
                .filter(pv -> {
                    UserVideoProgress progress =
                            progressMap.get(pv.getVideo().getId());

                    return progress == null ||
                            !Boolean.TRUE.equals(progress.getRemoved());
                })
                .map(pv -> {
                    UserVideoProgress progress =
                            progressMap.get(pv.getVideo().getId());

                    return new VideoResponse(
                            pv.getVideo().getId(),
                            pv.getVideo().getYoutubeVideoId(),
                            pv.getVideo().getTitle(),
                            pv.getVideo().getThumbnailUrl(),
                            pv.getPosition(),
                            progress != null && Boolean.TRUE.equals(
                                    progress.getWatched()
                            ),
                            false
                    );
                })
                .toList();

        return new PagedPlaylistVideosResponse(
                videos,
                videoPage.getNumber(),
                videoPage.getTotalPages(),
                videoPage.getTotalElements(),
                videoPage.getSize(),
                videoPage.hasNext(),
                videoPage.hasPrevious()
        );
    }
}
