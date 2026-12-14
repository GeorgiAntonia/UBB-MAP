package dto.report;

import java.time.YearMonth;

/**
 * The number of friendships created in a month.
 *
 * @param month the month
 * @param count the number of friendships created
 */
public record MonthFriendCount(YearMonth month, long count) {
}
