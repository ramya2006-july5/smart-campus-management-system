package smartcampus.controller;

import smartcampus.dao.UserDAO;
import smartcampus.model.User;
import smartcampus.util.CampusException;
import smartcampus.util.FileExportUtil;
import smartcampus.util.PasswordUtil;
import smartcampus.util.ValidationUtil;

/**
 * Handles login authentication, password verification, and session audit logging.
 */
public class AuthController {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws CampusException {
        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireNonBlank(password, "Password");

        User user = userDAO.findByUsername(username.trim());
        if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new CampusException("Invalid username or password.");
        }
        FileExportUtil.logActivity(user.getUsername(), "Logged in as " + user.getRole());
        return user;
    }

    public void logout(User user) {
        if (user != null) {
            FileExportUtil.logActivity(user.getUsername(), "Logged out");
        }
    }
}
