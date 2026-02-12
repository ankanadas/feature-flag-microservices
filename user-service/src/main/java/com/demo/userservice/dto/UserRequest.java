package com.demo.userservice.dto;

public class UserRequest {
    private String name;
    private String email;
    private String tier;

    public UserRequest() {
    }

    public UserRequest(String name, String email, String tier) {
        this.name = name;
        this.email = email;
        this.tier = tier;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }
}
