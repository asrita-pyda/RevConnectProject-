package rev.connect.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import rev.connect.dao.PostDAO;
import rev.connect.model.Post;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostServiceTest {

    @Mock
    private PostDAO postDAO;

    @Mock
    private ProductService productService;

    @InjectMocks
    private PostService postService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPost_success() {
        Post post = new Post();
        post.setUserId(1);
        post.setContent("JUnit post");

        when(postDAO.createPost(post)).thenReturn(true);

        assertTrue(postService.createPost(post));
        verify(postDAO, times(1)).createPost(post);
    }

    @Test
    void createPost_emptyContent_throwsException() {
        Post post = new Post();
        post.setUserId(1);
        post.setContent("");

        assertThrows(IllegalArgumentException.class, () -> postService.createPost(post));
        verifyNoInteractions(postDAO);
    }

    @Test
    void getUserPosts_doesNotThrow() {
        when(postDAO.getPostsByUser(1)).thenReturn(Collections.emptyList());

        List<Post> posts = assertDoesNotThrow(() -> postService.getUserPosts(1));
        assertNotNull(posts);
        verify(postDAO, times(1)).getPostsByUser(1);
    }

    @Test
    void getFeed_doesNotThrow() {
        when(postDAO.getFeed(1)).thenReturn(Collections.emptyList());

        List<Post> feed = assertDoesNotThrow(() -> postService.getFeed(1));
        assertNotNull(feed);
        verify(postDAO, times(1)).getFeed(1);
    }

    @Test
    void getTrendingPosts_doesNotThrow() {
        when(postDAO.getTrendingPosts()).thenReturn(Collections.emptyList());

        List<Post> trending = assertDoesNotThrow(() -> postService.getTrendingPosts());
        assertNotNull(trending);
        verify(postDAO, times(1)).getTrendingPosts();
    }

}
