package com.example.wildozonshop.network;

public class RegisterRequest {
    public String username;
    public String password;

    public RegisterRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}