package rev.connect.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

class ConnectionRequestTest {

    @Test
    void testConnectionRequestGettersAndSetters() {
        ConnectionRequest request = new ConnectionRequest();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        request.setRequestId(1);
        request.setSenderId(10);
        request.setReceiverId(20);
        request.setStatus("PENDING");
        request.setCreatedAt(now);

        assertEquals(1, request.getRequestId());
        assertEquals(10, request.getSenderId());
        assertEquals(20, request.getReceiverId());
        assertEquals("PENDING", request.getStatus());
        assertEquals(now, request.getCreatedAt());
    }

    @Test
    void testConnectionRequestConstructor() {
        ConnectionRequest request =
                new ConnectionRequest(10, 20, "PENDING");

        assertEquals(10, request.getSenderId());
        assertEquals(20, request.getReceiverId());
        assertEquals("PENDING", request.getStatus());
    }
}
