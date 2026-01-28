package rev.connect.model;

import java.sql.Timestamp;

public class Share {
    private int shareId;
    private int postId;
    private int userId;
    private Timestamp createdAt;

    public Share() {
    }

    public Share(int shareId, int postId, int userId, Timestamp createdAt) {
        this.shareId = shareId;
        this.postId = postId;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    public int getShareId() {
        return shareId;
    }

    public void setShareId(int shareId) {
        this.shareId = shareId;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
