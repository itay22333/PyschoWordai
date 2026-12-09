package com.example.pyschowordai;
public final class Users {
    private final String uid, email;
    private String fullName;
    private final long createdAt;
    public Users(String uid, String fullName, String email, long createdAt) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.createdAt = createdAt;
    }
    public String getUid() { return uid; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public long getCreatedAt() { return createdAt; }
    public void updateProfile(String fullName) { this.fullName = fullName.trim(); }
}
