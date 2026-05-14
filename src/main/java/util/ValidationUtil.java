package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ValidationUtil {

    // Validate that a string is not empty or null
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Validate username (letters, numbers, underscore, 3–20 chars)
    public static boolean isValidUsername(String username) {
        return username != null && username.matches("^[a-zA-Z0-9_]{3,20}$");
    }

    // Validate password (at least 4 chars)
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 4;
    }

    // Validate numeric fields (weight, height, duration, calories)
    public static boolean isPositiveNumber(String number) {
        try {
            return Double.parseDouble(number) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Validate date (format: yyyy-MM-dd)
    public static boolean isValidDate(String dateStr) {
        try {
            LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // Check valid range for body fat percentage
    public static boolean isValidBodyFat(double bodyFat) {
        return bodyFat >= 0 && bodyFat <= 100;
    }

    // Combined validation for login fields
    public static boolean validateLogin(String username, String password) {
        return isValidUsername(username) && isValidPassword(password);
    }

    // Validation for workout input
    public static boolean validateWorkout(String exercise, String duration, String calories) {
        return isNotEmpty(exercise) && isPositiveNumber(duration) && isPositiveNumber(calories);
    }

    // Validation for progress input
    public static boolean validateProgress(String weight, String bodyFat) {
        return isPositiveNumber(weight) && isPositiveNumber(bodyFat);
    }

    // Validation for goal input
    public static boolean validateGoal(String description, String date) {
        return isNotEmpty(description) && isValidDate(date);
    }
}
