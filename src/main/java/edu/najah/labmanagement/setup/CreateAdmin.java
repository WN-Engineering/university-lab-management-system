
package edu.najah.labmanagement.setup;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.util.PasswordUtil;
import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Arrays;

public class CreateAdmin {

    public static void main(String[] args) {

        Console console = System.console();

        if (console == null) {
            System.out.println("No console detected.");
            System.out.println("Run this program directly from CMD or PowerShell.");
            return;
        }

        AppUserDAO userDAO = new AppUserDAO();

        try {
            for (AppUser user : userDAO.getAllUsers()) {
                if ("ADMIN".equals(user.getRole())) {
                    console.printf("An ADMIN account already exists.%n");
                    return;
                }
            }

            String username = console.readLine("Enter ADMIN username: ").trim();

            if (username.isEmpty()) {
                console.printf("Username cannot be empty.%n");
                return;
            }

            if (userDAO.getUserByUsername(username) != null) {
                console.printf("This username already exists.%n");
                return;
            }

            char[] passwordChars = console.readPassword("Enter ADMIN password: ");
            char[] confirmChars = console.readPassword("Confirm ADMIN password: ");

            try {
                if (passwordChars == null || confirmChars == null
                        || passwordChars.length == 0) {
                    console.printf("Password cannot be empty.%n");
                    return;
                }

                if (!Arrays.equals(passwordChars, confirmChars)) {
                    console.printf("Passwords do not match.%n");
                    return;
                }

                String password = new String(passwordChars);

                if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
                    console.printf("Password cannot exceed 72 UTF-8 bytes.%n");
                    return;
                }

                String passwordHash = PasswordUtil.hashPassword(password);

                AppUser admin = new AppUser(username, passwordHash, "ADMIN");

                int adminId = userDAO.addUser(admin);

                console.printf("ADMIN account created successfully. ID: %d%n", adminId);

            } finally {
                Arrays.fill(passwordChars, '\0');
                Arrays.fill(confirmChars, '\0');
            }

        } catch (SQLException e) {
            console.printf("Database error: %s%n", e.getMessage());
        } catch (Exception e) {
            console.printf("Error: %s%n", e.getMessage());
        }
    }
}
