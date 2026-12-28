
package youtube_tracker.entity;

import jakarta.persistence.*;
import jakarta.persistence.Index;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "user_playlists",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "playlist_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_user_playlist_active",
                        columnList = "user_id, active"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class UserPlaylist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;

    private LocalDateTime addedAt;

    private Boolean active = true;
}
