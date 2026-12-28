package youtube_tracker.repository;

import youtube_tracker.entity.PlaylistVideo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaylistVideoRepository
        extends JpaRepository<PlaylistVideo, Long> {

    List<PlaylistVideo> findByPlaylistIdOrderByPositionAsc(Long playlistId);

    boolean existsByPlaylistIdAndVideoId(Long playlistId, Long videoId);


    List<PlaylistVideo> findByPlaylist_IdOrderByPositionAsc(Long playlistId);

}