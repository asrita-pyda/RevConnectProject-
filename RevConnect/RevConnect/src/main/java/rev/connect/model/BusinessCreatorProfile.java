package rev.connect.model;

public class BusinessCreatorProfile {
    private int bcProfileId;
    private int userId;
    private String category;
    private String detailedBio;
    private String address;
    private String contactInfo;
    private String businessHours;

    public BusinessCreatorProfile() {
    }

    public BusinessCreatorProfile(int bcProfileId, int userId, String category, String detailedBio, String address,
            String contactInfo, String businessHours) {
        this.bcProfileId = bcProfileId;
        this.userId = userId;
        this.category = category;
        this.detailedBio = detailedBio;
        this.address = address;
        this.contactInfo = contactInfo;
        this.businessHours = businessHours;
    }

    public int getBcProfileId() {
        return bcProfileId;
    }

    public void setBcProfileId(int bcProfileId) {
        this.bcProfileId = bcProfileId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDetailedBio() {
        return detailedBio;
    }

    public void setDetailedBio(String detailedBio) {
        this.detailedBio = detailedBio;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getBusinessHours() {
        return businessHours;
    }

    public void setBusinessHours(String businessHours) {
        this.businessHours = businessHours;
    }

    @Override
    public String toString() {
        return "BusinessCreatorProfile{" +
                "bcProfileId=" + bcProfileId +
                ", userId=" + userId +
                ", category='" + category + '\'' +
                ", detailedBio='" + detailedBio + '\'' +
                ", address='" + address + '\'' +
                ", contactInfo='" + contactInfo + '\'' +
                ", businessHours='" + businessHours + '\'' +
                '}';
    }
}
