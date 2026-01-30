package com.example.bean;

import com.example.dao.UserDAO;
import com.example.dao.impl.UserDAOImpl;
import com.example.model.User;
import com.example.util.JwtUtil;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.Serializable;

@Named
@RequestScoped
public class AuthBean implements Serializable {

    private String username;
    private String password;

    private final UserDAO userDAO = new UserDAOImpl();


    public String login() {
        User user = userDAO.login(username, password);

        if (user != null) {
            String token = JwtUtil.generateToken(user.getUsername());

            FacesContext context = FacesContext.getCurrentInstance();
            ExternalContext externalContext = context.getExternalContext();

            Cookie cookie = new Cookie("AUTH_TOKEN", token);
            cookie.setHttpOnly(true); // Prevent JS access (XSS protection)
            cookie.setSecure(false);  // Set to true if using HTTPS in production
            cookie.setPath("/");      // Available for the whole app
            cookie.setMaxAge(86400);  // 1 day (in seconds)

            ((HttpServletResponse) externalContext.getResponse()).addCookie(cookie);

            return "index.xhtml?faces-redirect=true";
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Login Failed", "Invalid username or password"));
            return null;
        }
    }

    public String register() {
        if (userDAO.isUsernameTaken(username)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Registration Failed", "Username '" + username + "' is already taken."));
            return null;
        }

        User newUser = new User(username, password);

        if (userDAO.register(newUser)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Account created! You can now sign in."));

            this.username = "";
            this.password = "";
            return null;
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Registration failed due to a database error."));
            return null;
        }
    }

    public String logout() {
        FacesContext context = FacesContext.getCurrentInstance();

        Cookie cookie = new Cookie("AUTH_TOKEN", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);

        ((HttpServletResponse) context.getExternalContext().getResponse()).addCookie(cookie);

        return "login.xhtml?faces-redirect=true";
    }

    public boolean isLoggedIn() {
        FacesContext context = FacesContext.getCurrentInstance();
        HttpServletRequest request = (HttpServletRequest) context.getExternalContext().getRequest();

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("AUTH_TOKEN".equals(c.getName()) && c.getValue() != null && !c.getValue().isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}