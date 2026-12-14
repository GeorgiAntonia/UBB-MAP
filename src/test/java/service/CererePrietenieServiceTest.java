package service;

import domain.CererePrietenie;
import domain.StatusCererePrietenie;
import domain.Utilizator;
import exceptions.ServiceException;
import exceptions.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import repository.Repository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for friendship-request operations.
 */
class CererePrietenieServiceTest {
    @Mock
    private Repository<Long, Utilizator> userRepository;
    @Mock
    private Repository<Long, CererePrietenie> requestRepository;
    @Mock
    private PrietenieService friendshipService;

    private CererePrietenieService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new CererePrietenieService(
                userRepository, requestRepository, friendshipService);
    }

    @Test
    void selfRequestThrows() {
        assertThrows(ValidationException.class,
                () -> service.sendRequest(1L, 1L));
    }

    @Test
    void duplicatePendingRequestThrows() {
        Utilizator first = user(1L, "Ana", "Pop");
        Utilizator second = user(2L, "Bogdan", "Ionescu");
        CererePrietenie pending = new CererePrietenie(
                10L, 1L, 2L, StatusCererePrietenie.PENDING,
                LocalDateTime.now());

        when(userRepository.findOne(1L)).thenReturn(first);
        when(userRepository.findOne(2L)).thenReturn(second);
        when(friendshipService.getAllPrietenie()).thenReturn(List.of());
        when(requestRepository.findAll()).thenReturn(List.of(pending));

        assertThrows(ServiceException.class,
                () -> service.sendRequest(2L, 1L));
    }

    @Test
    void approvalUpdatesStatusAndSavesFriendship() {
        CererePrietenie request = new CererePrietenie(
                10L, 1L, 2L, StatusCererePrietenie.PENDING,
                LocalDateTime.now());
        when(requestRepository.findOne(10L)).thenReturn(request);
        when(requestRepository.update(request)).thenReturn(null);

        service.respond(10L, 2L, StatusCererePrietenie.APPROVED);

        assertEquals(StatusCererePrietenie.APPROVED, request.getStatus());
        verify(requestRepository).update(request);
        verify(friendshipService).addPrietenie(1L, 2L);
    }

    @Test
    void rejectionUpdatesStatusAndDoesNotSaveFriendship() {
        CererePrietenie request = new CererePrietenie(
                11L, 1L, 2L, StatusCererePrietenie.PENDING,
                LocalDateTime.now());
        when(requestRepository.findOne(11L)).thenReturn(request);
        when(requestRepository.update(request)).thenReturn(null);

        service.respond(11L, 2L, StatusCererePrietenie.REJECTED);

        assertEquals(StatusCererePrietenie.REJECTED, request.getStatus());
        verify(requestRepository).update(request);
        verify(friendshipService, never()).addPrietenie(any(), any());
    }

    private Utilizator user(Long id, String lastName, String firstName) {
        Utilizator user = new Utilizator(lastName, firstName);
        user.setId(id);
        return user;
    }
}
