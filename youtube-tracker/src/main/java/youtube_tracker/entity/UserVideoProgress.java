
package youtube_tracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "user_video_progress",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "video_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_user_watched",
                        columnList = "user_id, watched"
                ),
                @Index(
                        name = "idx_user_removed",
                        columnList = "user_id, removed"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class UserVideoProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    private Boolean watched = false;

    private LocalDateTime watchedAt;

    private Boolean removed = false;
}
