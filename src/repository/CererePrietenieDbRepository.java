package repository;

import domain.CererePrietenie;
import domain.StatusCererePrietenie;
import domain.Validator;
import exceptions.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** JDBC repository for friendship requests. */
public class CererePrietenieDbRepository implements Repository<Long, CererePrietenie> {
    private final Validator<CererePrietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates a JDBC repository for friendship requests.
     *
     * @param validator the validator applied to friendship requests
     * @param url the database connection URL
     * @param user the database user name
     * @param password the database user's password
     */
    public CererePrietenieDbRepository(Validator<CererePrietenie> validator,
                                       String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds a friendship request by database identifier.
     *
     * @param id the request identifier
     * @return the matching request, or {@code null} if it does not exist
     */
    @Override
    public CererePrietenie findOne(Long id) {
        if (id == null) throw new IllegalArgumentException("The request ID cannot be null!");
        return find("SELECT id, from_id, to_id, status, date FROM friend_requests WHERE id = ?",
                id).stream().findFirst().orElse(null);
    }

    /**
     * Returns all friendship requests ordered by identifier.
     *
     * @return all stored friendship requests
     */
    @Override
    public Iterable<CererePrietenie> findAll() {
        return find("SELECT id, from_id, to_id, status, date FROM friend_requests ORDER BY id");
    }

    /**
     * Inserts a friendship request and assigns its generated database identifier.
     *
     * @param entity the request to insert
     * @return {@code null} if inserted
     */
    @Override
    public CererePrietenie save(CererePrietenie entity) {
        if (entity == null) throw new IllegalArgumentException("The request cannot be null!");
        validator.validate(entity);
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, entity.getFromId());
            statement.setLong(2, entity.getToId());
            statement.setString(3, entity.getStatus().name());
            statement.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) entity.setId(keys.getLong(1));
            }
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Could not save friendship request", e);
        }
    }

    /**
     * Deletes a friendship request by identifier.
     *
     * @param id the request identifier
     * @return the deleted request, or {@code null} if it does not exist
     */
    @Override
    public CererePrietenie delete(Long id) {
        if (id == null) throw new IllegalArgumentException("The request ID cannot be null!");
        CererePrietenie existing = findOne(id);
        if (existing == null) return null;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM friend_requests WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
            return existing;
        } catch (SQLException e) {
            throw new RepositoryException("Could not delete friendship request", e);
        }
    }

    /**
     * Updates the status and date of an existing friendship request.
     *
     * @param entity the request to update
     * @return {@code null} if updated
     */
    @Override
    public CererePrietenie update(CererePrietenie entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("The request and its ID cannot be null!");
        }
        validator.validate(entity);
        String sql = "UPDATE friend_requests SET status = ?, date = ? WHERE id = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getStatus().name());
            statement.setTimestamp(2, Timestamp.valueOf(entity.getDate()));
            statement.setLong(3, entity.getId());
            return statement.executeUpdate() == 1 ? null : entity;
        } catch (SQLException e) {
            throw new RepositoryException("Could not update friendship request", e);
        }
    }

    /**
     * Returns all requests received by a user, paginated.
     *
     * @param userId the recipient identifier
     * @param pageable the requested page
     * @return the received requests and the total received-request count
     */
    public Page<CererePrietenie> findReceivedOnPage(Long userId, Pageable pageable) {
        if (userId == null) throw new IllegalArgumentException("The user ID cannot be null!");
        if (pageable == null) throw new IllegalArgumentException("The pageable cannot be null!");
        long total = count("SELECT COUNT(*) FROM friend_requests WHERE to_id = ?", userId);
        List<CererePrietenie> list = find(
                "SELECT id, from_id, to_id, status, date FROM friend_requests " +
                "WHERE to_id = ? ORDER BY id LIMIT ? OFFSET ?",
                userId, pageable.getPageSize(), pageable.getOffset());
        return new Page<>(list, total);
    }

    private long count(String sql, Long userId) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getLong(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not count friendship requests", e);
        }
    }

    private List<CererePrietenie> find(String sql, Object... parameters) {
        List<CererePrietenie> resultList = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    resultList.add(new CererePrietenie(
                            result.getLong("id"),
                            result.getLong("from_id"),
                            result.getLong("to_id"),
                            StatusCererePrietenie.valueOf(result.getString("status")),
                            result.getTimestamp("date").toLocalDateTime()));
                }
            }
            return resultList;
        } catch (SQLException e) {
            throw new RepositoryException("Could not load friendship requests", e);
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
