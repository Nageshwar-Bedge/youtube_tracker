
package youtube_tracker.repository;

import youtube_tracker.entity.UserVideoProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserVideoProgressRepository
        extends JpaRepository<UserVideoProgress, Long> {

    Optional<UserVideoProgress> findByUser_IdAndVideo_Id(
            Long userId, Long videoId);

    List<UserVideoProgress> findByUser_IdAndWatchedTrue(
            Long userId);

    List<UserVideoProgress> findByUser_IdAndRemovedTrue(
            Long userId);

    List<UserVideoProgress> findByUser_IdAndVideo_IdIn(
            Long userId,
            List<Long> videoIds
    );
}


