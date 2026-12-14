package service;

import domain.CererePrietenie;
import domain.Prietenie;
import domain.StatusCererePrietenie;
import domain.Tuple;
import domain.Utilizator;
import dto.report.FriendSuggestion;
import dto.report.HistoryEntry;
import dto.report.MonthFriendCount;
import dto.report.StatusCount;
import dto.report.UserFriendCount;
import repository.Repository;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Computes social-network reports using streams.
 */
public class ReportService {
    private final Repository<Long, Utilizator> userRepository;
    private final Repository<Tuple<Long, Long>, Prietenie> friendshipRepository;
    private final Repository<Long, CererePrietenie> requestRepository;

    /**
     * Creates a report service from the social-network repositories.
     *
     * @param userRepository repository containing users
     * @param friendshipRepository repository containing friendships
     * @param requestRepository repository containing friendship requests
     */
    public ReportService(Repository<Long, Utilizator> userRepository,
                         Repository<Tuple<Long, Long>, Prietenie> friendshipRepository,
                         Repository<Long, CererePrietenie> requestRepository) {
        if (userRepository == null || friendshipRepository == null || requestRepository == null) {
            throw new IllegalArgumentException("The repositories cannot be null.");
        }
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.requestRepository = requestRepository;
    }

    /**
     * Returns friendships and sent or received requests for one user in a period.
     *
     * @param userId current user identifier
     * @param from inclusive start date and time
     * @param to inclusive end date and time
     * @return activity entries sorted chronologically
     */
    public List<HistoryEntry> history(Long userId, LocalDateTime from, LocalDateTime to) {
        requirePeriod(userId, from, to);

        Stream<HistoryEntry> friendshipEntries = StreamSupport
                .stream(friendshipRepository.findAll().spliterator(), false)
                .filter(friendship -> belongsTo(friendship, userId))
                .filter(friendship -> !friendship.getData().isBefore(from)
                        && !friendship.getData().isAfter(to))
                .map(friendship -> {
                    Long otherId = friendship.getId().getFirst().equals(userId)
                            ? friendship.getId().getSecond() : friendship.getId().getFirst();
                    return new HistoryEntry(friendship.getData(), "Friendship",
                            userName(otherId), null);
                });

        Stream<HistoryEntry> requestEntries = StreamSupport
                .stream(requestRepository.findAll().spliterator(), false)
                .filter(request -> request.getFromId().equals(userId)
                        || request.getToId().equals(userId))
                .filter(request -> !request.getDate().isBefore(from)
                        && !request.getDate().isAfter(to))
                .map(request -> {
                    boolean sent = request.getFromId().equals(userId);
                    Long otherId = sent ? request.getToId() : request.getFromId();
                    return new HistoryEntry(request.getDate(),
                            sent ? "Request sent" : "Request received",
                            userName(otherId), request.getStatus());
                });

        return Stream.concat(friendshipEntries, requestEntries)
                .sorted(Comparator.comparing(HistoryEntry::date))
                .collect(Collectors.toList());
    }

    /**
     * Returns the users with the largest numbers of friends.
     *
     * @param n maximum number of users
     * @return top users ordered by friend count descending, then name
     */
    public List<UserFriendCount> topUsers(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("N must be positive.");
        }
        Map<Long, Set<Long>> friendsByUser = friendsByUser();
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .map(user -> new UserFriendCount(user,
                        friendsByUser.getOrDefault(user.getId(), Set.of()).size()))
                .sorted(Comparator.comparingLong(UserFriendCount::friendCount).reversed()
                        .thenComparing(stat -> stat.user().getNume(),
                                Comparator.nullsLast(String::compareTo))
                        .thenComparing(stat -> stat.user().getPrenume(),
                                Comparator.nullsLast(String::compareTo)))
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Returns friends of friends who are not already friends with the current user.
     *
     * @param userId current user identifier
     * @return suggestions ordered by the number of common friends descending
     */
    public List<FriendSuggestion> suggestions(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("The user ID cannot be null.");
        }
        Map<Long, Set<Long>> friendsByUser = friendsByUser();
        Set<Long> directFriends = friendsByUser.getOrDefault(userId, Set.of());
        Set<Long> candidates = directFriends.stream()
                .flatMap(friendId -> friendsByUser
                        .getOrDefault(friendId, Set.of()).stream())
                .filter(candidateId -> !candidateId.equals(userId))
                .filter(candidateId -> !directFriends.contains(candidateId))
                .collect(Collectors.toSet());

        return candidates.stream()
                .map(candidateId -> {
                    Set<Long> candidateFriends =
                            friendsByUser.getOrDefault(candidateId, Set.of());
                    long common = directFriends.stream()
                            .filter(candidateFriends::contains)
                            .count();
                    return new FriendSuggestion(userRepository.findOne(candidateId), common);
                })
                .filter(suggestion -> suggestion.user() != null)
                .sorted(Comparator.comparingLong(FriendSuggestion::commonFriendCount).reversed()
                        .thenComparing(suggestion -> suggestion.user().getNume(),
                                Comparator.nullsLast(String::compareTo))
                        .thenComparing(suggestion -> suggestion.user().getPrenume(),
                                Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    /**
     * Counts friendship requests by status.
     *
     * @return one count for every request status, including zero counts
     */
    public List<StatusCount> requestStatusCounts() {
        Map<StatusCererePrietenie, Long> counts = StreamSupport
                .stream(requestRepository.findAll().spliterator(), false)
                .collect(Collectors.groupingBy(CererePrietenie::getStatus,
                        Collectors.counting()));
        return Arrays.stream(StatusCererePrietenie.values())
                .map(status -> new StatusCount(status,
                        counts.getOrDefault(status, 0L)))
                .collect(Collectors.toList());
    }

    /**
     * Counts new friendships per month.
     *
     * @return monthly counts ordered chronologically
     */
    public List<MonthFriendCount> friendshipsPerMonth() {
        return StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .collect(Collectors.groupingBy(
                        friendship -> YearMonth.from(friendship.getData()),
                        TreeMap::new,
                        Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new MonthFriendCount(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    private Map<Long, Set<Long>> friendsByUser() {
        return StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .flatMap(friendship -> Stream.of(
                        new AbstractMap.SimpleEntry<>(friendship.getId().getFirst(),
                                friendship.getId().getSecond()),
                        new AbstractMap.SimpleEntry<>(friendship.getId().getSecond(),
                                friendship.getId().getFirst())))
                .collect(Collectors.groupingBy(
                        AbstractMap.SimpleEntry::getKey,
                        Collectors.mapping(AbstractMap.SimpleEntry::getValue,
                                Collectors.toSet())));
    }

    private boolean belongsTo(Prietenie friendship, Long userId) {
        return friendship.getId().getFirst().equals(userId)
                || friendship.getId().getSecond().equals(userId);
    }

    private String userName(Long userId) {
        Utilizator user = userRepository.findOne(userId);
        return user == null ? "#" + userId
                : user.getNume() + " " + user.getPrenume();
    }

    private void requirePeriod(Long userId, LocalDateTime from, LocalDateTime to) {
        if (userId == null || from == null || to == null) {
            throw new IllegalArgumentException("The user and both dates are required.");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must not be after the end date.");
        }
    }
}
