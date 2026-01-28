package rev.connect.model;

public class Profile {
    private int profileId;
    private int userId;
    private String name;
    private String bio;
    private String profilePicPath;
    private String location;
    private String website;
    private boolean isVerified;

    public Profile() {
    }

    public Profile(int profileId, int userId, String name, String bio, String profilePicPath, String location,
            String website) {
        this(profileId, userId, name, bio, profilePicPath, location, website, false);
    }

    public Profile(int profileId, int userId, String name, String bio, String profilePicPath, String location,
            String website, boolean isVerified) {
        this.profileId = profileId;
        this.userId = userId;
        this.name = name;
        this.bio = bio;
        this.profilePicPath = profilePicPath;
        this.location = location;
        this.website = website;
        this.isVerified = isVerified;
    }

    public int getProfileId() {
        return profileId;
    }

    public void setProfileId(int profileId) {
        this.profileId = profileId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfilePicPath() {
        return profilePicPath;
    }

    public void setProfilePicPath(String profilePicPath) {
        this.profilePicPath = profilePicPath;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    @Override
    public String toString() {
        return "Profile{" +
                "profileId=" + profileId +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", bio='" + bio + '\'' +
                ", profilePicPath='" + profilePicPath + '\'' +
                ", location='" + location + '\'' +
                ", website='" + website + '\'' +
                '}';
    }
}
