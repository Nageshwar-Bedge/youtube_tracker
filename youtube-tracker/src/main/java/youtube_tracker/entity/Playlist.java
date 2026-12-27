package youtube_tracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "playlists")
@Getter
@Setter
@NoArgsConstructor
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String youtubePlaylistId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String thumbnailUrl;

    private Integer totalVideos;

    @OneToMany(mappedBy = "playlist")
    private List<autoscrollPlaylistVideo> playlistVideos;

    @OneToMany(mappedBy = "playlist")
    private List<UserPlaylist> userPlaylists;
}