package com.example.bean;

import com.example.dao.FarmerDAO;
import com.example.dao.impl.FarmerDAOImpl;
import com.example.model.Farmer;
import com.example.model.Location;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * JSF Managed Bean for Farmer operations
 * @Named makes this bean accessible in JSF pages
 * @ViewScoped keeps the bean alive during the view lifecycle
 */
@Named("farmerBean")
@ViewScoped
public class FarmerBean implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private FarmerDAO farmerDAO;
    private Farmer farmer;
    private List<Farmer> farmers;
    
    /**
     * Initialize the bean after construction
     */
    @PostConstruct
    public void init() {
        farmerDAO = new FarmerDAOImpl();
        farmer = new Farmer();
        loadFarmers();
    }

    /**
     * Load all farmers from database
     */
    public void loadFarmers() {
        farmers = farmerDAO.getAllFarmers();
    }
    
    /**
     * Add a new farmer
     */
    public void addFarmer() {
        boolean success = farmerDAO.addFarmer(farmer);
        
        if (success) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, 
                    "Success", "Farmer added successfully!"));
            
            farmer = new Farmer();
            
            loadFarmers();
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Error", "Failed to add farmer."));
        }
    }
    
    /**
     * Delete a farmer
     */
    public void deleteFarmer(Long id) {
        boolean success = farmerDAO.deleteFarmer(id);
        
        if (success) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, 
                    "Success", "Farmer deleted successfully!"));
            loadFarmers();
        } else {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Error", "Failed to delete farmer."));
        }
    }
    
    public Farmer getFarmer() {
        return farmer;
    }
    
    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }
    
    public List<Farmer> getFarmers() {
        return farmers;
    }
    
    public void setFarmers(List<Farmer> farmers) {
        this.farmers = farmers;
    }

    public Location[] getLocations() {
        return Location.values();
    }

}
