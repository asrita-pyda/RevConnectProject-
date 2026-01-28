package rev.connect.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

class UserConnectionTest {

    @Test
    void testUserConnectionGettersAndSetters() {
        UserConnection connection = new UserConnection();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        connection.setConnectionId(1);
        connection.setRequesterId(100);
        connection.setReceiverId(200);
        connection.setStatus("ACCEPTED");
        connection.setCreatedAt(now);

        assertEquals(1, connection.getConnectionId());
        assertEquals(100, connection.getRequesterId());
        assertEquals(200, connection.getReceiverId());
        assertEquals("ACCEPTED", connection.getStatus());
        assertEquals(now, connection.getCreatedAt());
    }
}
