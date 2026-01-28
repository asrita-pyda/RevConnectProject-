package rev.connect.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

class PostTest {

    @Test
    void testPostGettersAndSetters() {
        Post post = new Post();

        Timestamp now = new Timestamp(System.currentTimeMillis());

        post.setPostId(1);
        post.setUserId(10);
        post.setContent("Test post");
        post.setPromotional(true);
        post.setImagePath("img/path.png");
        post.setScheduledTime(now);
        post.setCreatedAt(now);
        post.setUpdatedAt(now);

        assertEquals(1, post.getPostId());
        assertEquals(10, post.getUserId());
        assertEquals("Test post", post.getContent());
        assertTrue(post.isPromotional());
        assertEquals("img/path.png", post.getImagePath());
        assertEquals(now, post.getScheduledTime());
        assertEquals(now, post.getCreatedAt());
        assertEquals(now, post.getUpdatedAt());
    }

    @Test
    void testPostConstructor() {
        Timestamp now = new Timestamp(System.currentTimeMillis());

        Post post = new Post(
                1, 10, "Hello", false,
                null, null, now, now
        );

        assertEquals(1, post.getPostId());
        assertEquals(10, post.getUserId());
        assertEquals("Hello", post.getContent());
        assertFalse(post.isPromotional());
    }
}
