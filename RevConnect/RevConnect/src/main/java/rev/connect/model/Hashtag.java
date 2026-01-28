package rev.connect.model;

import java.sql.Timestamp;

public class Hashtag {
    private int hashtagId;
    private String tagName;
    private Timestamp createdAt;

    public Hashtag() {
    }

    public Hashtag(int hashtagId, String tagName, Timestamp createdAt) {
        this.hashtagId = hashtagId;
        this.tagName = tagName;
        this.createdAt = createdAt;
    }

    public int getHashtagId() {
        return hashtagId;
    }

    public void setHashtagId(int hashtagId) {
        this.hashtagId = hashtagId;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Hashtag{" +
                "hashtagId=" + hashtagId +
                ", tagName='" + tagName + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
