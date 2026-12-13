package com.mycompany.kursova;

public class User {
    private int userID;
    private String userName;
    private String status;

    public User(int userID, String userName, String status) {
        this.userID = userID;
        this.userName = userName;
        this.status = status;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(status);
    }
}
