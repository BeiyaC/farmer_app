package com.example.dao;

import com.example.model.User;

/**
 * DAO Interface for User operations.
 * Defines the contract for user management (register, login, check existence).
 */
public interface UserDAO {

    /**
     * Register a new user in the database.
     * @param user The user object containing username and plain password.
     * @return true if registration was successful, false otherwise.
     */
    boolean register(User user);

    /**
     * Authenticate a user by username and password.
     * @param username The username to check.
     * @param password The plain text password to verify.
     * @return The User object if credentials are valid, null otherwise.
     */
    User login(String username, String password);

    /**
     * Check if a username already exists in the database.
     * @param username The username to check.
     * @return true if the username is taken, false otherwise.
     */
    boolean isUsernameTaken(String username);
}