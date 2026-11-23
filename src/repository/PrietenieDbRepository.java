package repository;

import domain.Prietenie;
import domain.Utilizator;
import domain.Tuple;
import domain.Validator;
import exceptions.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import util.paging.Page;
import util.paging.Pageable;

/** Repository for persisting friendships in the PostgreSQL database. */
public class PrietenieDbRepository implements Repository<Tuple<Long, Long>, Prietenie> {
    private final Validator<Prietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates a friendship repository configured for a database connection.
     *
     * @param validator the validator applied to friendships
     * @param url the database connection URL
     * @param user the database user name
     * @param password the database user's password
     */
    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds a friendship by its two user IDs.
     *
     * @param id the two user IDs identifying the friendship
     * @return the matching friendship, or {@code null} if not found
     * @throws IllegalArgumentException if {@code id} or either ID is {@code null}
     * @throws RepositoryException if the database operation fails
     */
    @Override
    public Prietenie findOne(Tuple<Long, Long> id) {
        requireId(id);
        String sql = "SELECT id1, id2, friends_from FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id.getFirst());
            statement.setLong(2, id.getSecond());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readFriendship(result) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not find friendship", e);
        }
    }

    /**
     * Returns all friendships.
     *
     * @return all friendships
     * @throws RepositoryException if the database operation fails
     */
    @Override
    public Iterable<Prietenie> findAll() {
        String sql = "SELECT id1, id2, friends_from FROM friendships ORDER BY id1, id2";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Prietenie> friendships = new ArrayList<>();
            while (result.next()) {
                friendships.add(readFriendship(result));
            }
            return friendships;
        } catch (SQLException e) {
            throw new RepositoryException("Could not load friendships", e);
        }
    }

    /**
     * Saves a friendship.
     *
     * @param entity the friendship to save
     * @return the existing friendship if its user IDs are already present; otherwise {@code null}
     * @throws IllegalArgumentException if {@code entity} is {@code null}
     * @throws exceptions.ValidationException if the friendship is invalid
     * @throws RepositoryException if the database operation fails
     */
    @Override
    public Prietenie save(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity cannot be null!");
        }
        validator.validate(entity);
        Prietenie existing = findOne(entity.getId());
        if (existing != null) {
            return existing;
        }
        String sql = "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, entity);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Could not save friendship", e);
        }
    }

    /**
     * Finds one page of a user's friends using SQL pagination.
     *
     * @param userId the identifier of the user whose friends are requested
     * @param pageable the requested page
     * @return the friends on the page and the total friend count
     * @throws IllegalArgumentException if {@code userId} or {@code pageable} is invalid
     * @throws RepositoryException if the database operation fails
     */
    public Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable) {
        if (userId == null) throw new IllegalArgumentException("The user ID cannot be null!");
        if (pageable == null) throw new IllegalArgumentException("The pageable cannot be null!");
        String countSql = "SELECT COUNT(*) AS total FROM friendships f " +
                "WHERE f.id1 = ? OR f.id2 = ?";
        String pageSql = "SELECT u.id, u.first_name, u.last_name FROM friendships f " +
                "JOIN users u ON u.id = CASE WHEN f.id1 = ? THEN f.id2 ELSE f.id1 END " +
                "WHERE f.id1 = ? OR f.id2 = ? ORDER BY u.id LIMIT ? OFFSET ?";
        try (Connection connection = openConnection()) {
            long total;
            try (PreparedStatement countStatement = connection.prepareStatement(countSql)) {
                countStatement.setLong(1, userId);
                countStatement.setLong(2, userId);
                try (ResultSet countResult = countStatement.executeQuery()) {
                    countResult.next();
                    total = countResult.getLong("total");
                }
            }
            List<Utilizator> friends = new ArrayList<>();
            try (PreparedStatement pageStatement = connection.prepareStatement(pageSql)) {
                pageStatement.setLong(1, userId);
                pageStatement.setLong(2, userId);
                pageStatement.setLong(3, userId);
                pageStatement.setInt(4, pageable.getPageSize());
                pageStatement.setInt(5, pageable.getOffset());
                try (ResultSet result = pageStatement.executeQuery()) {
                    while (result.next()) {
                        Utilizator friend = new Utilizator(result.getString("last_name"), result.getString("first_name"));
                        friend.setId(result.getLong("id"));
                        friends.add(friend);
                    }
                }
            }
            return new Page<>(friends, total);
        } catch (SQLException e) {
            throw new RepositoryException("Could not page friends", e);
        }
    }

    /**
     * Deletes a friendship by its two user IDs.
     *
     * @param id the two user IDs identifying the friendship
     * @return the deleted friendship, or {@code null} if not found
     * @throws IllegalArgumentException if {@code id} or either ID is {@code null}
     * @throws RepositoryException if the database operation fails
     */
    @Override
    public Prietenie delete(Tuple<Long, Long> id) {
        requireId(id);
        Prietenie existing = findOne(id);
        if (existing == null) {
            return null;
        }
        String sql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id.getFirst());
            statement.setLong(2, id.getSecond());
            return statement.executeUpdate() == 1 ? existing : null;
        } catch (SQLException e) {
            throw new RepositoryException("Could not delete friendship", e);
        }
    }

    /**
     * Updates the timestamp of an existing friendship.
     *
     * @param entity the friendship containing the updated timestamp
     * @return {@code null} if updated; otherwise the supplied friendship
     * @throws IllegalArgumentException if {@code entity} or its ID is {@code null}
     * @throws exceptions.ValidationException if the friendship is invalid
     * @throws RepositoryException if the database operation fails
     */
    @Override
    public Prietenie update(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity cannot be null!");
        }
        requireId(entity.getId());
        validator.validate(entity);
        String sql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(entity.getData()));
            statement.setLong(2, entity.getId().getFirst());
            statement.setLong(3, entity.getId().getSecond());
            return statement.executeUpdate() == 1 ? null : entity;
        } catch (SQLException e) {
            throw new RepositoryException("Could not update friendship", e);
        }
    }

    private Prietenie readFriendship(ResultSet result) throws SQLException {
        return new Prietenie(result.getLong("id1"), result.getLong("id2"),
                result.getTimestamp("friends_from").toLocalDateTime());
    }

    private void bind(PreparedStatement statement, Prietenie entity) throws SQLException {
        statement.setLong(1, entity.getId().getFirst());
        statement.setLong(2, entity.getId().getSecond());
        statement.setTimestamp(3, Timestamp.valueOf(entity.getData()));
    }

    private void requireId(Tuple<Long, Long> id) {
        if (id == null || id.getFirst() == null || id.getSecond() == null) {
            throw new IllegalArgumentException("The friendship IDs cannot be null!");
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

}
