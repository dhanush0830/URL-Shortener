package Shortner.UrlShortner.dto;

import org.springframework.data.domain.Page;
import java.util.List;

/**
 * A standard pagination response envelope that wraps Spring Data Page objects.
 * Prevents direct exposure of internal Spring database details to external clients.
 *
 * @param <T> the type of list elements
 */
public record PageResponse<T>(
    List<T> content,
    int pageNumber,
    int pageSize,
    long totalElements,
    int totalPages,
    boolean isLast
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isLast()
        );
    }
}
