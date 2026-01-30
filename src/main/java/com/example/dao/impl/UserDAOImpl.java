package com.example.dao.impl;

import com.example.dao.UserDAO;
import com.example.model.User;
import com.example.util.DatabaseUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

/**
 * Implementation of UserDAO - handles secure database operations for users.
 */
public class UserDAOImpl implements UserDAO {

    private static final String INSERT_USER =
            "INSERT INTO users (username, password_hash) VALUES (?, ?)";

    private static final String SELECT_USER_BY_USERNAME =
            "SELECT id, username, password_hash FROM users WHERE username = ?";

    private static final String CHECK_USERNAME_EXISTS =
            "SELECT count(*) FROM users WHERE username = ?";

    @Override
    public boolean register(User user) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = DatabaseUtil.getConnection();

            String hashed = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());

            statement = connection.prepareStatement(INSERT_USER);
            statement.setString(1, user.getUsername());
            statement.setString(2, hashed);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(connection, statement, null);
        }
    }

    @Override
    public User login(String username, String password) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        User user = null;

        try {
            connection = DatabaseUtil.getConnection();
            statement = connection.prepareStatement(SELECT_USER_BY_USERNAME);
            statement.setString(1, username);
            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String storedHash = resultSet.getString("password_hash");

                if (BCrypt.checkpw(password, storedHash)) {
                    user = new User();
                    user.setId(resultSet.getLong("id"));
                    user.setUsername(resultSet.getString("username"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(connection, statement, resultSet);
        }

        return user;
    }

    @Override
    public boolean isUsernameTaken(String username) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseUtil.getConnection();
            statement = connection.prepareStatement(CHECK_USERNAME_EXISTS);
            statement.setString(1, username);
            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(connection, statement, resultSet);
        }

        return false;
    }

    /**
     * Helper method to close database resources safely
     */
    private void closeResources(Connection connection, Statement statement, ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        DatabaseUtil.closeConnection(connection);
    }
}