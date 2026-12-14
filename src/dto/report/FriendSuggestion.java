package dto.report;

import domain.Utilizator;

/**
 * A suggested friend and the number of friends shared with the current user.
 *
 * @param user the suggested user
 * @param commonFriendCount the number of common friends
 */
public record FriendSuggestion(Utilizator user, long commonFriendCount) {
}
