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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Handles reader registration, login and logout.
 *
 * There are two kinds of accounts:
 *   - reader accounts created on the Register page: they can log in and read
 *     articles and categories, but they cannot open the Admin Console;
 *   - administrator (developer) accounts that already exist (for example the
 *     required test account 1 / 1): they can also create, edit and delete content.
 *
 * A successful login stores the username and the role in the HTTP session so
 * they are remembered across later requests.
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
            return isAdmin(session) ? "redirect:/admin" : "redirect:/home";
        }
        return "login";
    }

    // POST /login - check the submitted username and password
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        Optional<Admin> account = adminService.authenticate(username, password);
        if (account.isEmpty()) {
            // Keep the typed username, but never send the password back to the page
            model.addAttribute("error", "Invalid username or password. Please try again.");
            model.addAttribute("username", username);
            return "login";
        }

        Admin loggedIn = account.get();

        // Store the logged-in user and the role in the session. The interceptor
        // and the navigation bar both read these values.
        session.setAttribute(SessionKeys.LOGGED_IN_ADMIN, loggedIn.getUsername());
        session.setAttribute(SessionKeys.LOGGED_IN_ROLE, loggedIn.getRole());

        if (loggedIn.isAdmin()) {
            // Administrators (developers) go straight to the Admin Console
            return "redirect:/admin";
        }

        // Readers stay on the public pages; the Admin Console is not available to them
        redirectAttributes.addFlashAttribute("welcome",
                "Welcome, " + loggedIn.getUsername()
                        + "! You are logged in as a reader. You can read all articles and categories, "
                        + "but only administrator accounts can create, edit or delete content.");
        return "redirect:/home";
    }

    // GET /register - show the registration form for a new reader account
    @GetMapping("/register")
    public String showRegisterPage(HttpSession session) {
        // Already logged in? No need to register another account right now
        if (session.getAttribute(SessionKeys.LOGGED_IN_ADMIN) != null) {
            return isAdmin(session) ? "redirect:/admin" : "redirect:/home";
        }
        return "register";
    }

    // POST /register - create a new reader account with a hashed password
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           HttpSession session,
                           Model model) {
        if (session.getAttribute(SessionKeys.LOGGED_IN_ADMIN) != null) {
            return isAdmin(session) ? "redirect:/admin" : "redirect:/home";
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
                // AdminService hashes the password before it is stored.
                // Self-registration always creates a READER account, never an administrator.
                adminService.registerReader(cleanUsername, password);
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

    // GET /access-denied - shown when a logged-in reader tries to open the Admin Console
    @GetMapping("/access-denied")
    public String accessDenied(HttpSession session) {
        if (session.getAttribute(SessionKeys.LOGGED_IN_ADMIN) == null) {
            return "redirect:/login?required=true";
        }
        return "access-denied";
    }

    // GET /logout - end the session and return to the public home page
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/home";
    }

    // Small helper: true when the current session belongs to an administrator (developer)
    private boolean isAdmin(HttpSession session) {
        return Admin.ROLE_ADMIN.equals(session.getAttribute(SessionKeys.LOGGED_IN_ROLE));
    }
}
