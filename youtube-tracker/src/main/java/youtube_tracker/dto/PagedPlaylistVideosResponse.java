package youtube_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PagedPlaylistVideosResponse {

    private List<VideoResponse> videos;

    private int currentPage;

    private int totalPages;

    private long totalItems;

    private int pageSize;

    private boolean hasNext;

    private boolean hasPrevious;
}