package rev.connect.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import rev.connect.dao.ConnectionDAO;
import rev.connect.model.UserConnection;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConnectionServiceTest {

    @Mock
    private ConnectionDAO connectionDAO;

    @InjectMocks
    private ConnectionService connectionService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getPendingRequests_doesNotThrow() {
        when(connectionDAO.getPendingRequests(1)).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> {
            List<UserConnection> requests = connectionService.getPendingRequests(1);
            assertNotNull(requests);
        });

        verify(connectionDAO, times(1)).getPendingRequests(1);
    }
}
