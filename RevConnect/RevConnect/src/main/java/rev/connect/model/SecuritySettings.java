package rev.connect.model;

public class SecuritySettings {
    private int securityId;
    private int userId;
    private String securityQuestion;
    private String securityAnswerHash;
    private String passwordHint;

    public SecuritySettings() {
    }

    public SecuritySettings(int securityId, int userId, String securityQuestion, String securityAnswerHash,
            String passwordHint) {
        this.securityId = securityId;
        this.userId = userId;
        this.securityQuestion = securityQuestion;
        this.securityAnswerHash = securityAnswerHash;
        this.passwordHint = passwordHint;
    }

    public int getSecurityId() {
        return securityId;
    }

    public void setSecurityId(int securityId) {
        this.securityId = securityId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public String getSecurityAnswerHash() {
        return securityAnswerHash;
    }

    public void setSecurityAnswerHash(String securityAnswerHash) {
        this.securityAnswerHash = securityAnswerHash;
    }

    public String getPasswordHint() {
        return passwordHint;
    }

    public void setPasswordHint(String passwordHint) {
        this.passwordHint = passwordHint;
    }

    @Override
    public String toString() {
        return "SecuritySettings{" +
                "securityId=" + securityId +
                ", userId=" + userId +
                ", securityQuestion='" + securityQuestion + '\'' +
                ", securityAnswerHash='" + securityAnswerHash + '\'' +
                ", passwordHint='" + passwordHint + '\'' +
                '}';
    }
}
