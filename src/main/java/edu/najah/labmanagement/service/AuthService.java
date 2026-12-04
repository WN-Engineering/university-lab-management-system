
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.util.PasswordUtil;
import edu.najah.labmanagement.util.SessionManager;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthService {

    private final AppUserDAO appUserDAO;
    private final AuthorizationService authorizationService;

    public AuthService() {
        this.appUserDAO = new AppUserDAO();
        this.authorizationService = new AuthorizationService();
    }

    public AppUser login(String username, String password)
            throws SQLException {

        validateUsername(username);

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        AppUser user = appUserDAO.getUserByUsername(username.trim());

        if (user == null
                || !PasswordUtil.checkPassword(
                        password,
                        user.getPasswordHash()
                )) {

            throw new SecurityException(
                    "Invalid username or password."
            );
        }

        if (!isValidRole(user.getRole())) {
            throw new SecurityException("Invalid user role.");
        }

        AppUser safeUser = createSafeUser(user);

        SessionManager.setCurrentUser(safeUser);

        return safeUser;
    }

    public void logout() {
        SessionManager.clearSession();
    }

    public int createUser(
            String username,
            String password,
            String role
    ) throws SQLException {

        authorizationService.requireAdmin();

        validateUsername(username);
        validateNewPassword(password);
        validateRole(role);

        String passwordHash = PasswordUtil.hashPassword(password);

        AppUser user = new AppUser(
                username.trim(),
                passwordHash,
                role
        );

        return appUserDAO.addUser(user);
    }

    public List<AppUser> getAllUsers() throws SQLException {

        authorizationService.requireAdmin();

        List<AppUser> users = appUserDAO.getAllUsers();
        List<AppUser> safeUsers = new ArrayList<>();

        for (AppUser user : users) {
            safeUsers.add(createSafeUser(user));
        }

        return safeUsers;
    }

    public AppUser getUserById(int userId) throws SQLException {

        authorizationService.requireAdmin();
        validateId(userId);

        AppUser user = appUserDAO.getUserById(userId);

        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        return createSafeUser(user);
    }

    public boolean updateUsername(int userId, String username)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(userId);
        validateUsername(username);

        AppUser existingUser = appUserDAO.getUserById(userId);

        if (existingUser == null) {
            throw new IllegalArgumentException("User not found.");
        }

        AppUser updatedUser = new AppUser(
                userId,
                username.trim(),
                null,
                existingUser.getRole(),
                existingUser.getCreatedAt()
        );

        if (!appUserDAO.updateUser(updatedUser)) {
            throw new IllegalArgumentException("User not found.");
        }

        AppUser currentUser = SessionManager.getCurrentUser();

        if (currentUser != null && currentUser.getUserId() == userId) {
            currentUser.setUsername(username.trim());
        }

        return true;
    }

    public boolean changePassword(
            String currentPassword,
            String newPassword
    ) throws SQLException {

        AppUser currentUser =
                authorizationService.requireAuthenticatedUser();

        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException(
                    "Current password is required."
            );
        }

        validateNewPassword(newPassword);

        AppUser user = appUserDAO.getUserById(
                currentUser.getUserId()
        );

        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if (!PasswordUtil.checkPassword(
                currentPassword,
                user.getPasswordHash()
        )) {
            throw new SecurityException(
                    "Current password is incorrect."
            );
        }

        String newPasswordHash =
                PasswordUtil.hashPassword(newPassword);

        return appUserDAO.updatePassword(
                currentUser.getUserId(),
                newPasswordHash
        );
    }

    public boolean updateUserRole(int userId, String role)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(userId);
        validateRole(role);

        AppUser currentUser = SessionManager.getCurrentUser();

        if (currentUser.getUserId() == userId) {
            throw new IllegalArgumentException(
                    "You cannot change your own role."
            );
        }

        AppUser existingUser = appUserDAO.getUserById(userId);

        if (existingUser == null) {
            throw new IllegalArgumentException("User not found.");
        }

        return appUserDAO.updateUserRole(userId, role);
    }

    private AppUser createSafeUser(AppUser user) {

        return new AppUser(
                user.getUserId(),
                user.getUsername(),
                null,
                user.getRole(),
                user.getCreatedAt()
        );
    }

    private void validateUsername(String username) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (username.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Username cannot exceed 50 characters."
            );
        }
    }

    private void validateNewPassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        int passwordBytes = password.getBytes(
                StandardCharsets.UTF_8
        ).length;

        if (passwordBytes > 72) {
            throw new IllegalArgumentException(
                    "Password cannot exceed 72 UTF-8 bytes."
            );
        }
    }

    private void validateRole(String role) {

        if (!isValidRole(role)) {
            throw new IllegalArgumentException(
                    "Role must be ADMIN or STAFF."
            );
        }
    }

    private boolean isValidRole(String role) {

        return "ADMIN".equals(role) || "STAFF".equals(role);
    }

    private void validateId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be greater than zero."
            );
        }
    }
}
