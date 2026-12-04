
package edu.najah.labmanagement.util;

import edu.najah.labmanagement.model.AppUser;

public class SessionManager {

    private static AppUser currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(AppUser user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        currentUser = user;
    }

    public static AppUser getCurrentUser() {
        return currentUser;
    }

    public static void clearSession() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
