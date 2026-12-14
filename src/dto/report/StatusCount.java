package dto.report;

import domain.StatusCererePrietenie;

/**
 * The number of friendship requests having a status.
 *
 * @param status the request status
 * @param count the number of requests with that status
 */
public record StatusCount(StatusCererePrietenie status, long count) {
}
