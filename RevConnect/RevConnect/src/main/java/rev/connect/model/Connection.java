package rev.connect.model;

import java.sql.Timestamp;

public class Connection {
    private int connectionId;
    private int requesterId;
    private int receiverId;
    private String status; 
    private Timestamp createdAt;

    public Connection() {
    }

    public Connection(int connectionId, int requesterId, int receiverId, String status, Timestamp createdAt) {
        this.connectionId = connectionId;
        this.requesterId = requesterId;
        this.receiverId = receiverId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(int connectionId) {
        this.connectionId = connectionId;
    }

    public int getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(int requesterId) {
        this.requesterId = requesterId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Connection{" +
                "connectionId=" + connectionId +
                ", requesterId=" + requesterId +
                ", receiverId=" + receiverId +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
