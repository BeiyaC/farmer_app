package com.example.servlet;

import com.example.dao.FarmerDAO;
import com.example.dao.impl.FarmerDAOImpl;
import com.example.model.Farmer;
import com.example.model.Location;// Import the new Enum [cite: 52, 53]

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Servlet for handling Farmer operations
 * Updated to handle Location Enum conversion
 */
@WebServlet("/farmers")
public class FarmerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private FarmerDAO farmerDAO;

    @Override
    public void init() throws ServletException {
        farmerDAO = new FarmerDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Farmer> farmers = farmerDAO.getAllFarmers();
        request.setAttribute("farmers", farmers);
        request.getRequestDispatcher("/listFarmers.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String locationStr = request.getParameter("location");
        String phoneNumber = request.getParameter("phoneNumber");

        Farmer farmer = new Farmer();
        farmer.setName(name);

        if (locationStr != null && !locationStr.isEmpty()) {
            try {
                Location locationEnum = Location.valueOf(locationStr);
                farmer.setLocation(locationEnum);
            } catch (IllegalArgumentException e) {
                farmer.setLocation(null);
            }
        }

        farmer.setPhoneNumber(phoneNumber);

        boolean success = farmerDAO.addFarmer(farmer);

        if (success) {
            request.getSession().setAttribute("message", "Farmer added successfully!");
        } else {
            request.getSession().setAttribute("error", "Failed to add farmer.");
        }

        response.sendRedirect(request.getContextPath() + "/farmers");
    }
}