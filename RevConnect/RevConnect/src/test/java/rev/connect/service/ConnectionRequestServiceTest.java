package rev.connect.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import rev.connect.dao.ConnectionRequestDAO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConnectionRequestServiceTest {

    @Mock
    private ConnectionRequestDAO requestDAO;

    @Mock
    private ConnectionService connectionService;

    @InjectMocks
    private ConnectionRequestService requestService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void sendRequest_successOrFalse() {
        when(requestDAO.isRequestExists(1, 2)).thenReturn(false);
        when(requestDAO.sendRequest(1, 2)).thenReturn(true);

        assertDoesNotThrow(() -> assertTrue(requestService.sendRequest(1, 2)));
    }

    @Test
    void sendRequest_self_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> requestService.sendRequest(1, 1));
    }

    @Test
    void rejectRequest_doesNotThrow() {
        when(requestDAO.updateStatus(1, "REJECTED")).thenReturn(true);
        assertDoesNotThrow(() -> assertTrue(requestService.rejectRequest(1)));
    }

}
