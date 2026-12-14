package dto.report;

import domain.StatusCererePrietenie;

import java.time.LocalDateTime;

/**
 * One chronological entry in the current user's activity history.
 *
 * @param date the activity date and time
 * @param type the activity type
 * @param counterpart the other user involved in the activity
 * @param status the friendship-request status, or {@code null} for friendships
 */
public record HistoryEntry(
        LocalDateTime date,
        String type,
        String counterpart,
        StatusCererePrietenie status) {
}
