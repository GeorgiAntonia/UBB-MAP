package dto.report;

import domain.Utilizator;

/**
 * A user and the number of that user's friendships.
 *
 * @param user the user
 * @param friendCount the number of friends
 */
public record UserFriendCount(Utilizator user, long friendCount) {
}
