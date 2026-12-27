package youtube_tracker.service;


import youtube_tracker.config.YouTubeConfig;
import youtube_tracker.dto.youtube.YouTubePlaylistResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class YouTubeService {

    private final RestClient restClient;
    private final YouTubeConfig youTubeConfig;

    public YouTubeService(YouTubeConfig youTubeConfig) {
        this.youTubeConfig = youTubeConfig;

        this.restClient = RestClient.builder()
                .baseUrl("https://www.googleapis.com/youtube/v3")
                .build();
    }

    public YouTubePlaylistResponse getPlaylistDetails(String playlistId) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/playlists")
                        .queryParam("part", "snippet,contentDetails")
                        .queryParam("id", playlistId)
                        .queryParam("key", youTubeConfig.getApiKey())
                        .build())
                .retrieve()
                .body(YouTubePlaylistResponse.class);
    }
}