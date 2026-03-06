package lk.javainstitute.fidocart.admindrawer.models;

public class ManageUser {
    private String userId;
    private String fname,lname;
    private String email;
    private String mobile;
    private String profileImageUrl;
    private String status;

    public ManageUser() { }

    public ManageUser(String userId, String fname, String lname, String email, String mobile, String profileImageUrl, String status) {
        this.userId = userId;
        this.fname = fname;
        this.lname = lname;
        this.email = email;
        this.mobile = mobile;
        this.profileImageUrl = profileImageUrl;
        this.status = status;
    }

    public ManageUser(String fname, String lname, String email, String mobile, String profileImageUrl, String status) {
        this.fname = fname;
        this.lname = lname;
        this.email = email;
        this.mobile = mobile;
        this.profileImageUrl = profileImageUrl;
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFname() {
        return fname;
    }

    public void setFname(String fname) {
        this.fname = fname;
    }

    public String getLname() {
        return lname;
    }

    public void setLname(String lname) {
        this.lname = lname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

