package domain;

import java.time.LocalDateTime;

/** Persists a friendship request between two users. */
public class CererePrietenie extends Entity<Long> {
    private final Long fromId;
    private final Long toId;
    private StatusCererePrietenie status;
    private final LocalDateTime date;

    /**
     * Creates a pending friendship request for the current date and time.
     *
     * @param fromId sender identifier
     * @param toId recipient identifier
     */
    public CererePrietenie(Long fromId, Long toId) {
        this(null, fromId, toId, StatusCererePrietenie.PENDING, LocalDateTime.now());
    }

    /**
     * Creates a friendship request with an explicit status and date.
     *
     * @param fromId sender identifier
     * @param toId recipient identifier
     * @param status request status
     * @param date request date
     */
    public CererePrietenie(Long fromId, Long toId, StatusCererePrietenie status, LocalDateTime date) {
        this(null, fromId, toId, status, date);
    }

    /**
     * Creates a friendship request with a database identifier.
     *
     * @param id request identifier
     * @param fromId sender identifier
     * @param toId recipient identifier
     * @param status request status
     * @param date request date
     */
    public CererePrietenie(Long id, Long fromId, Long toId,
                           StatusCererePrietenie status, LocalDateTime date) {
        setId(id);
        this.fromId = fromId;
        this.toId = toId;
        this.status = status == null ? StatusCererePrietenie.PENDING : status;
        this.date = date == null ? LocalDateTime.now() : date;
    }

    /** @return sender identifier */
    public Long getFromId() { return fromId; }
    /** @return recipient identifier */
    public Long getToId() { return toId; }
    /** @return sender identifier */
    public Long getFrom() { return fromId; }
    /** @return recipient identifier */
    public Long getTo() { return toId; }
    /** @return the request status */
    public StatusCererePrietenie getStatus() { return status; }
    /**
     * Sets the request status.
     *
     * @param status the new status
     */
    public void setStatus(StatusCererePrietenie status) {
        if (status == null) throw new IllegalArgumentException("The request status cannot be null!");
        this.status = status;
    }
    /** @return request date and time */
    public LocalDateTime getDate() { return date; }
    /** @return request date and time */
    public LocalDateTime getData() { return date; }
}
