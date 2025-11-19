package com.team4.LaboratoryManagement.utils;

/**
 * Utility class for password validation and related operations
 */
public final class PasswordUtils {
    
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final String PASSWORD_PATTERN = "^(?=.*[A-Za-z])(?=.*\\d).+$";

    private PasswordUtils() {
        // Utility class - prevent instantiation
    }

    /**
     * Validates if a password meets the requirements:
     * - At least 8 characters long
     * - Contains at least one letter
     * - Contains at least one number
     * 
     * @param password The password to validate
     * @return true if password is valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }
        return password.matches(PASSWORD_PATTERN);
    }

    /**
     * Gets the password validation error message
     * 
     * @return The error message describing password requirements
     */
    public static String getPasswordValidationMessage() {
        return "Password must be at least " + MIN_PASSWORD_LENGTH + 
               " characters long, include letters and numbers";
    }
}


