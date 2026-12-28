
package youtube_tracker.repository;

import youtube_tracker.entity.UserPlaylist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPlaylistRepository
        extends JpaRepository<UserPlaylist, Long> {

    Optional<UserPlaylist> findByUser_IdAndPlaylist_Id(
            Long userId, Long playlistId);

    List<UserPlaylist> findByUser_IdAndActiveTrue(Long userId);

    boolean existsByUser_IdAndPlaylist_Id(
            Long userId, Long playlistId);

    @EntityGraph(attributePaths = {"video"})
    List<PlaylistVideo> findByPlaylist_IdOrderByPositionAsc(
            Long playlistId
    );
}
