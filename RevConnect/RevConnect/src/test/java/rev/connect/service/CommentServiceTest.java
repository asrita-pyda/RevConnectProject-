package rev.connect.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import rev.connect.dao.CommentDAO;
import rev.connect.dao.PostDAO;
import rev.connect.model.Comment;
//import rev.connect.model.Post;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentServiceTest {

    @Mock
    private CommentDAO commentDAO;

    @Mock
    private PostDAO postDAO;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CommentService commentService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addComment_emptyContent_throwsException() {
        Comment comment = new Comment();
        comment.setPostId(1);
        comment.setUserId(1);
        comment.setContent("");

        assertThrows(IllegalArgumentException.class,
                () -> commentService.addComment(comment));

        verifyNoInteractions(commentDAO);
    }

    @Test
    void addComment_invalidPost_throwsException() {
        Comment comment = new Comment();
        comment.setPostId(9999);
        comment.setUserId(1);
        comment.setContent("Test");

        when(postDAO.getPostById(9999)).thenReturn(null);

        assertThrows(RuntimeException.class,
                () -> commentService.addComment(comment));

        verifyNoInteractions(commentDAO);
    }
}
