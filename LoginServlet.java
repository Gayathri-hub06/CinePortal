package com.cineportal.servlet;

import com.cineportal.dao.UserDAO;
import com.cineportal.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * LoginServlet - Handles user login and registration requests.
 * URL: /login
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    /**
     * GET /login — Displays the login page.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // If already logged in, redirect to home
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect("index.jsp");
            return;
        }
        request.getRequestDispatcher("WEB-INF/views/login.jsp").forward(request, response);
    }

    /**
     * POST /login — Processes login form submission.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("login".equals(action)) {
            handleLogin(request, response);
        } else if ("register".equals(action)) {
            handleRegister(request, response);
        } else if ("logout".equals(action)) {
            handleLogout(request, response);
        }
    }

    /** Authenticates user credentials */
    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        String email    = request.getParameter("email");
        String password = request.getParameter("password");

        // Server-side input validation
        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Email and password are required.");
            request.getRequestDispatcher("WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        // Authenticate via DAO (SHA-256 comparison inside UserDAO)
        User user = userDAO.loginUser(email, password);

        if (user != null) {
            // Create session and store user info
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setMaxInactiveInterval(30 * 60); // 30-minute timeout

            // Redirect based on role
            if (user.isAdmin()) {
                response.sendRedirect("admin/dashboard.jsp");
            } else {
                response.sendRedirect("index.jsp");
            }
        } else {
            request.setAttribute("error", "Invalid email or password. Please try again.");
            request.getRequestDispatcher("WEB-INF/views/login.jsp").forward(request, response);
        }
    }

    /** Registers a new user account */
    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        String username = request.getParameter("username");
        String email    = request.getParameter("email");
        String password = request.getParameter("password");

        // Check if email already exists
        if (userDAO.emailExists(email)) {
            request.setAttribute("error", "This email is already registered.");
            request.getRequestDispatcher("WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPasswordHash(password); // Will be hashed inside UserDAO
        newUser.setRole("USER");

        boolean registered = userDAO.registerUser(newUser);

        if (registered) {
            request.setAttribute("success", "Registration successful! Please login.");
        } else {
            request.setAttribute("error", "Registration failed. Please try again.");
        }
        request.getRequestDispatcher("WEB-INF/views/login.jsp").forward(request, response);
    }

    /** Logs out the user by invalidating the session */
    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // Destroy all session attributes
        }
        response.sendRedirect("login");
    }
}
