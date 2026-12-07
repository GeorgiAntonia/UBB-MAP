package service;

import domain.CererePrietenie;
import domain.StatusCererePrietenie;
import domain.Utilizator;
import exceptions.RepositoryException;
import exceptions.ServiceException;
import exceptions.ValidationException;
import repository.CererePrietenieDbRepository;
import repository.Repository;
import util.paging.Page;
import util.paging.Pageable;
import util.observer.EntityChangeEvent;
import util.observer.Observable;

import java.util.stream.StreamSupport;

/** Business operations for friendship requests. */
public class CererePrietenieService extends Observable<EntityChangeEvent<CererePrietenie>> {
    private final Repository<Long, Utilizator> utilizatorRepository;
    private final Repository<Long, CererePrietenie> cerereRepository;
    private final PrietenieService prietenieService;

    /**
     * Creates the friendship-request service.
     *
     * @param utilizatorRepository the repository used to find users
     * @param cerereRepository the repository used to store friendship requests
     * @param prietenieService the service used to create approved friendships
     */
    public CererePrietenieService(
            Repository<Long, Utilizator> utilizatorRepository,
            Repository<Long, CererePrietenie> cerereRepository,
            PrietenieService prietenieService) {
        if (utilizatorRepository == null || cerereRepository == null || prietenieService == null) {
            throw new IllegalArgumentException("The repositories and service cannot be null!");
        }
        this.utilizatorRepository = utilizatorRepository;
        this.cerereRepository = cerereRepository;
        this.prietenieService = prietenieService;
    }

    /**
     * Sends a friendship request from one user to another.
     *
     * @param fromId sender ID
     * @param toId recipient ID
     * @return the new request
     */
    public CererePrietenie sendRequest(Long fromId, Long toId) {
        if (fromId == null || toId == null) throw new IllegalArgumentException("The user IDs cannot be null!");
        if (fromId.equals(toId)) throw new ValidationException("A user cannot send a request to themselves!");
        if (utilizatorRepository.findOne(fromId) == null || utilizatorRepository.findOne(toId) == null) {
            throw new ServiceException("Both users must exist!");
        }
        if (prietenieService.getAllPrietenie() != null
                && StreamSupport.stream(prietenieService.getAllPrietenie().spliterator(), false)
                .anyMatch(friendship -> friendship.getId().getFirst().equals(
                        fromId < toId ? fromId : toId)
                        && friendship.getId().getSecond().equals(
                        fromId < toId ? toId : fromId))) {
            throw new ServiceException("The users are already friends!");
        }
        boolean pending = StreamSupport.stream(cerereRepository.findAll().spliterator(), false)
                .anyMatch(request -> request.getStatus() == StatusCererePrietenie.PENDING
                        && ((request.getFromId().equals(fromId) && request.getToId().equals(toId))
                        || (request.getFromId().equals(toId) && request.getToId().equals(fromId))));
        if (pending) throw new ServiceException("A pending friendship request already exists!");

        CererePrietenie request = new CererePrietenie(fromId, toId);
        if (cerereRepository.save(request) != null) {
            throw new RepositoryException("Could not save friendship request");
        }
        notifyObservers(new EntityChangeEvent<>(EntityChangeEvent.Type.ADD, request));
        return request;
    }

    /**
     * Sends a friendship request using the Romanian operation name.
     *
     * @param fromId sender ID
     * @param toId recipient ID
     * @return the new request
     */
    public CererePrietenie trimiteCerere(Long fromId, Long toId) {
        return sendRequest(fromId, toId);
    }

    /**
     * Responds to a pending request. Only the recipient may answer.
     *
     * @param requestId request ID
     * @param recipientId recipient ID
     * @param status APPROVED or REJECTED
     * @return the updated request
     */
    public CererePrietenie respond(Long requestId, Long recipientId, StatusCererePrietenie status) {
        if (requestId == null || recipientId == null) {
            throw new IllegalArgumentException("The request and recipient IDs cannot be null!");
        }
        if (status != StatusCererePrietenie.APPROVED && status != StatusCererePrietenie.REJECTED) {
            throw new ValidationException("A request can only be approved or rejected!");
        }
        CererePrietenie request = cerereRepository.findOne(requestId);
        if (request == null) throw new ServiceException("The friendship request does not exist!");
        if (!request.getToId().equals(recipientId)) {
            throw new ValidationException("Only the recipient can respond to the request!");
        }
        if (request.getStatus() != StatusCererePrietenie.PENDING) {
            throw new ServiceException("The friendship request was already answered!");
        }

        request.setStatus(status);
        if (cerereRepository.update(request) != null) {
            throw new RepositoryException("Could not update friendship request");
        }
        if (status == StatusCererePrietenie.APPROVED) {
            prietenieService.addPrietenie(request.getFromId(), request.getToId());
        }
        notifyObservers(new EntityChangeEvent<>(EntityChangeEvent.Type.UPDATE, request));
        return request;
    }

    /**
     * Responds to a request using the Romanian operation name.
     *
     * @param requestId request ID
     * @param recipientId recipient ID
     * @param status APPROVED or REJECTED
     * @return the updated request
     */
    public CererePrietenie raspunde(Long requestId, Long recipientId, StatusCererePrietenie status) {
        return respond(requestId, recipientId, status);
    }

    /** Returns all requests received by the supplied user.
     *  @param userId the recipient identifier
     *  @return all received friendship requests
     */
    public Iterable<CererePrietenie> getReceivedRequests(Long userId) {
        if (userId == null) throw new IllegalArgumentException("The user ID cannot be null!");
        return StreamSupport.stream(cerereRepository.findAll().spliterator(), false)
                .filter(request -> request.getToId().equals(userId))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Returns one page of friendship requests received by a user.
     *
     * @param userId the recipient identifier
     * @param pageable the requested page
     * @return the received requests and the total received-request count
     * @throws UnsupportedOperationException if the configured repository does not support paging
     */
    public Page<CererePrietenie> getReceivedRequestsOnPage(Long userId, Pageable pageable) {
        if (!(cerereRepository instanceof CererePrietenieDbRepository)) {
            throw new UnsupportedOperationException("Request paging is available only for database repositories.");
        }
        return ((CererePrietenieDbRepository) cerereRepository)
                .findReceivedOnPage(userId, pageable);
    }
}
