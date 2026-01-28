package rev.connect.model;

import java.sql.Timestamp;

public class PostHashtag {
    private int postId;
    private int hashtagId;
    private Timestamp createdAt;

    public PostHashtag() {
    }

    public PostHashtag(int postId, int hashtagId, Timestamp createdAt) {
        this.postId = postId;
        this.hashtagId = hashtagId;
        this.createdAt = createdAt;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getHashtagId() {
        return hashtagId;
    }

    public void setHashtagId(int hashtagId) {
        this.hashtagId = hashtagId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
