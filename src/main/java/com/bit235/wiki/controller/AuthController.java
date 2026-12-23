// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.controller;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.service.AdminService;
import com.bit235.wiki.util.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Handles admin registration, login and logout.
 * A successful login stores the admin username in the HTTP session so it is
 * remembered across later requests.
 */
@Controller
public class AuthController {

    private final AdminService adminService;

    public AuthController(AdminService adminService) {
        this.adminService = adminService;
    }

    // GET /login - show the login form
    @GetMapping("/login")
    public String showLoginPage(HttpSession session) {
        // Already logged in? No need to show the form again
        if (session.getAttribute(SessionKeys.LOGGED_IN_ADMIN) != null) {
            return "redirect:/admin";
        }
        return "login";
    }

    // POST /login - check the submitted username and password
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Optional<Admin> admin = adminService.authenticate(username, password);
        if (admin.isEmpty()) {
            // Keep the typed username, but never send the password back to the page
            model.addAttribute("error", "Invalid username or password. Please try again.");
            model.addAttribute("username", username);
            return "login";
        }

        // Store the logged-in admin in the session. The interceptor and the
        // navigation bar both read this value.
        session.setAttribute(SessionKeys.LOGGED_IN_ADMIN, admin.get().getUsername());
        return "redirect:/admin";
    }

    // GET /register - show the registration form for a new admin account
    @GetMapping("/register")
    public String showRegisterPage(HttpSession session) {
        // Already logged in? No need to register another account right now
        if (session.getAttribute(SessionKeys.LOGGED_IN_ADMIN) != null) {
            return "redirect:/admin";
        }
        return "register";
    }

    // POST /register - create a new admin account with a hashed password
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           HttpSession session,
                           Model model) {
        if (session.getAttribute(SessionKeys.LOGGED_IN_ADMIN) != null) {
            return "redirect:/admin";
        }

        String cleanUsername = username == null ? "" : username.trim();
        String error = null;

        // Server-side validation (the browser also checks with HTML and JavaScript)
        if (cleanUsername.length() < 3 || cleanUsername.length() > 50) {
            error = "Username must be between 3 and 50 characters long.";
        } else if (password == null || password.length() < 4) {
            error = "Password must be at least 4 characters long.";
        } else if (!password.equals(confirmPassword)) {
            error = "The two passwords do not match.";
        }

        if (error == null) {
            try {
                // AdminService hashes the password before it is stored
                adminService.createAdmin(cleanUsername, password);
                return "redirect:/login?registered=true";
            } catch (IllegalArgumentException ex) {
                error = "That username is already taken. Please choose another one.";
            }
        }

        // Show the form again with the error. Keep the typed username, never the passwords.
        model.addAttribute("error", error);
        model.addAttribute("username", cleanUsername);
        return "register";
    }

    // GET /logout - end the session and return to the public home page
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/home";
    }
}
