
package youtube_tracker.repository;

import youtube_tracker.entity.PlaylistVideo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

public interface PlaylistVideoRepository
        extends JpaRepository<PlaylistVideo, Long> {

    List<PlaylistVideo> findByPlaylist_IdOrderByPositionAsc(
            Long playlistId
    );

    boolean existsByPlaylistIdAndVideoId(
            Long playlistId,
            Long videoId
    );

    Page<PlaylistVideo> findByPlaylist_Id(
            Long playlistId,
            Pageable pageable
    );

    @Query("""
        SELECT pv
        FROM PlaylistVideo pv
        JOIN FETCH pv.video
        WHERE pv.playlist.id = :playlistId
        ORDER BY pv.position ASC
    """)
    List<PlaylistVideo> findPlaylistVideosWithVideo(
            @Param("playlistId") Long playlistId
    );

    @EntityGraph(attributePaths = {"video"})
    List<PlaylistVideo> findByPlaylist_IdOrderByPositionAsc(
            Long playlistId
    );
}
