package com.example.dao;

import com.example.model.Farmer;
import java.util.List;

/**
 * DAO (Data Access Object) interface for Farmer operations
 * This defines what operations we can do with farmers in the database
 */
public interface FarmerDAO {
    
    /**
     * Add a new farmer to the database
     * @param farmer The farmer to add
     * @return true if successful, false otherwise
     */
    boolean addFarmer(Farmer farmer);
    
    /**
     * Get all farmers from the database
     * @return List of all farmers
     */
    List<Farmer> getAllFarmers();
    
    /**
     * Get a single farmer by ID
     * @param id The farmer's ID
     * @return The farmer, or null if not found
     */
    Farmer getFarmerById(Long id);
    
    /**
     * Update an existing farmer
     * @param farmer The farmer with updated data
     * @return true if successful, false otherwise
     */
    boolean updateFarmer(Farmer farmer);
    
    /**
     * Delete a farmer by ID
     * @param id The farmer's ID
     * @return true if successful, false otherwise
     */
    boolean deleteFarmer(Long id);
}
