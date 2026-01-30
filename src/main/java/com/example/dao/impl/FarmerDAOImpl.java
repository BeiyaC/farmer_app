package com.example.dao.impl;

import com.example.dao.FarmerDAO;
import com.example.model.Farmer;
import com.example.model.Location;
import com.example.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of FarmerDAO - handles actual database operations
 * Updated to support Location Enum mapping.
 */
public class FarmerDAOImpl implements FarmerDAO {

    private static final String INSERT_FARMER =
            "INSERT INTO farmers (name, location, phone_number) VALUES (?, ?::location_type, ?)";

    private static final String SELECT_ALL_FARMERS =
            "SELECT id, name, location, phone_number FROM farmers ORDER BY id";

    private static final String SELECT_FARMER_BY_ID =
            "SELECT id, name, location, phone_number FROM farmers WHERE id = ?";

    private static final String UPDATE_FARMER =
            "UPDATE farmers SET name = ?, location = ?::location_type, phone_number = ? WHERE id = ?";

    private static final String DELETE_FARMER =
            "DELETE FROM farmers WHERE id = ?";

    @Override
    public boolean addFarmer(Farmer farmer) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = DatabaseUtil.getConnection();
            statement = connection.prepareStatement(INSERT_FARMER);

            statement.setString(1, farmer.getName());

            // CONVERSION: Java Enum -> Database String
            if (farmer.getLocation() != null) {
                statement.setString(2, farmer.getLocation().name());
            } else {
                statement.setNull(2, Types.VARCHAR);
            }

            statement.setString(3, farmer.getPhoneNumber());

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
    public List<Farmer> getAllFarmers() {
        List<Farmer> farmers = new ArrayList<>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseUtil.getConnection();
            statement = connection.prepareStatement(SELECT_ALL_FARMERS);
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                farmers.add(mapResultSetToFarmer(resultSet));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(connection, statement, resultSet);
        }

        return farmers;
    }

    @Override
    public Farmer getFarmerById(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        Farmer farmer = null;

        try {
            connection = DatabaseUtil.getConnection();
            statement = connection.prepareStatement(SELECT_FARMER_BY_ID);
            statement.setLong(1, id);
            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                farmer = mapResultSetToFarmer(resultSet);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(connection, statement, resultSet);
        }

        return farmer;
    }

    @Override
    public boolean updateFarmer(Farmer farmer) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = DatabaseUtil.getConnection();
            statement = connection.prepareStatement(UPDATE_FARMER);

            statement.setString(1, farmer.getName());

            if (farmer.getLocation() != null) {
                statement.setString(2, farmer.getLocation().name());
            } else {
                statement.setNull(2, Types.VARCHAR);
            }

            statement.setString(3, farmer.getPhoneNumber());
            statement.setLong(4, farmer.getId());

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
    public boolean deleteFarmer(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = DatabaseUtil.getConnection();
            statement = connection.prepareStatement(DELETE_FARMER);
            statement.setLong(1, id);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(connection, statement, null);
        }
    }

    /**
     * Helper to map a ResultSet row to a Farmer object
     */
    private Farmer mapResultSetToFarmer(ResultSet resultSet) throws SQLException {
        Farmer farmer = new Farmer();
        farmer.setId(resultSet.getLong("id"));
        farmer.setName(resultSet.getString("name"));

        String locationStr = resultSet.getString("location");
        if (locationStr != null) {
            try {
                farmer.setLocation(Location.valueOf(locationStr));
            } catch (IllegalArgumentException e) {
                System.err.println("Unknown location in DB: " + locationStr);
                farmer.setLocation(null);
            }
        }

        farmer.setPhoneNumber(resultSet.getString("phone_number"));
        return farmer;
    }

    /**
     * Helper method to close database resources safely
     */
    private void closeResources(Connection connection, Statement statement, ResultSet resultSet) {
        if (resultSet != null) {
            try { resultSet.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (statement != null) {
            try { statement.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        DatabaseUtil.closeConnection(connection);
    }
}