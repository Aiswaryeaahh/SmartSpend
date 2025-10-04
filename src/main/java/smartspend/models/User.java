package com.smartspend.models;

import java.io.Serializable;

/**
 * Represents a simplified User model. For this local app, it's a placeholder.
 * A real application would use this for authentication.
 */
public class User implements Serializable {
    private final String userId;
    private final String username;

    public User(String userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
    
    // In a production app, password/hashed password fields would be here.
}