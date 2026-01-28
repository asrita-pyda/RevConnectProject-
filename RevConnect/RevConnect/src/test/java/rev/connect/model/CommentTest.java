package rev.connect.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

class CommentTest {

    @Test
    void testCommentGettersAndSetters() {
        Comment comment = new Comment();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        comment.setCommentId(1);
        comment.setPostId(2);
        comment.setUserId(3);
        comment.setContent("Nice post");
        comment.setUsername("asrita");
        comment.setCreatedAt(now);

        assertEquals(1, comment.getCommentId());
        assertEquals(2, comment.getPostId());
        assertEquals(3, comment.getUserId());
        assertEquals("Nice post", comment.getContent());
        assertEquals("asrita", comment.getUsername());
        assertEquals(now, comment.getCreatedAt());
    }
}
