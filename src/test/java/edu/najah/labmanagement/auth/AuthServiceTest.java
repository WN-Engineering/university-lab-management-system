
package edu.najah.labmanagement.auth;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.service.AuthService;
import edu.najah.labmanagement.util.PasswordUtil;
import edu.najah.labmanagement.util.SessionManager;
import java.sql.SQLException;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private final AuthService authService = new AuthService();
    private final AppUserDAO userDAO = new AppUserDAO();

    private int userId;
    private String username;
    private final String originalPassword = "OriginalPass123";
    private final String newPassword = "NewPassword123";

    @BeforeEach
    void setUp() throws SQLException {
        username = "auth_" + UUID.randomUUID().toString().substring(0, 8);

        userId = userDAO.addUser(
                new AppUser(
                        username,
                        PasswordUtil.hashPassword(originalPassword),
                        "STAFF"
                )
        );

        SessionManager.clearSession();
    }

    @AfterEach
    void tearDown() throws SQLException {
        SessionManager.clearSession();
        userDAO.deleteUser(userId);
    }

    @Test
    void shouldLoginAndReturnSafeUserWithoutPasswordHash()
            throws SQLException {

        AppUser loggedInUser = authService.login(
                username,
                originalPassword
        );

        assertNotNull(loggedInUser);
        assertEquals(userId, loggedInUser.getUserId());
        assertEquals(username, loggedInUser.getUsername());
        assertEquals("STAFF", loggedInUser.getRole());
        assertNull(loggedInUser.getPasswordHash());

        assertTrue(SessionManager.isLoggedIn());
        assertEquals(userId, SessionManager.getCurrentUser().getUserId());
    }

    @Test
    void shouldRejectInvalidPasswordAndClearSession()
            throws SQLException {

        SessionManager.setCurrentUser(
                new AppUser(0, "admin", null, "ADMIN", null)
        );

        assertThrows(
                SecurityException.class,
                () -> authService.login(username, "WrongPassword123")
        );

        assertFalse(SessionManager.isLoggedIn());
    }

    @Test
    void shouldRequireCorrectCurrentPasswordToChangePassword()
            throws SQLException {

        AppUser loggedInUser = authService.login(
                username,
                originalPassword
        );

        assertThrows(
                SecurityException.class,
                () -> authService.changePassword(
                        "WrongPassword123",
                        newPassword
                )
        );

        assertTrue(
                authService.changePassword(
                        originalPassword,
                        newPassword
                )
        );

        authService.logout();

        AppUser loggedInWithNewPassword = authService.login(
                username,
                newPassword
        );

        assertEquals(userId, loggedInWithNewPassword.getUserId());
        assertNull(loggedInWithNewPassword.getPasswordHash());
    }
}
