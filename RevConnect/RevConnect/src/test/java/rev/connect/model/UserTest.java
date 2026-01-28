package rev.connect.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserGettersAndSetters() {
        User user = new User();

        Timestamp now = new Timestamp(System.currentTimeMillis());

        user.setUserId(1);
        user.setEmail("asrita@example.com");
        user.setUsername("Asrita");
        user.setPasswordHash("hashed_password");
        user.setRole("USER");
        user.setPrivate(true);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        assertEquals(1, user.getUserId());
        assertEquals("asrita@example.com", user.getEmail());
        assertEquals("Asrita", user.getUsername());
        assertEquals("hashed_password", user.getPasswordHash());
        assertEquals("USER", user.getRole());
        assertTrue(user.isPrivate());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getUpdatedAt());
    }

    @Test
    void testParameterizedConstructor() {
        Timestamp created = new Timestamp(System.currentTimeMillis());
        Timestamp updated = new Timestamp(System.currentTimeMillis());

        User user = new User(
                2,
                "test@example.com",
                "testuser",
                "password_hash",
                "ADMIN",
                false,
                created,
                updated
        );

        assertEquals(2, user.getUserId());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("testuser", user.getUsername());
        assertEquals("password_hash", user.getPasswordHash());
        assertEquals("ADMIN", user.getRole());
        assertFalse(user.isPrivate());
        assertEquals(created, user.getCreatedAt());
        assertEquals(updated, user.getUpdatedAt());
    }
}
