package com.gradlemedium206.common.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for custom validation logic, email validation, phone validation,
 * and business rule validation.
 * 
 * This class provides common validation methods that can be used across the application
 * to enforce consistent validation rules for user inputs, data constraints, and business logic.
 *
 * @author gradlemedium206
 * @version 1.0
 */
public final class ValidationUtil {

    /**
     * Email validation pattern following RFC 5322 standard.
     * Matches most valid email addresses.
     */
    public static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$");

    /**
     * Phone number validation pattern.
     * Supports formats: 
     * - (123) 456-7890
     * - 123-456-7890
     * - 123.456.7890
     * - 1234567890
     * - +1 123 456 7890
     */
    public static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(\\+\\d{1,3}( )?)?((\\(\\d{3}\\))|\\d{3})[- .]?\\d{3}[- .]?\\d{4}$");

    /**
     * Password strength validation pattern.
     * Requires at least:
     * - 8 characters
     * - 1 uppercase letter
     * - 1 lowercase letter
     * - 1 number
     * - 1 special character
     */
    public static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$");

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ValidationUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Validates if the provided email address matches the standard email format.
     *
     * @param email the email address to validate
     * @return true if the email is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        return matcher.matches();
    }

    /**
     * Validates if the provided phone number matches the supported phone number formats.
     *
     * @param phoneNumber the phone number to validate
     * @return true if the phone number is valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        Matcher matcher = PHONE_PATTERN.matcher(phoneNumber);
        return matcher.matches();
    }

    /**
     * Validates if the provided password meets the strength requirements.
     * Password must have at least 8 characters, one uppercase letter,
     * one lowercase letter, one number and one special character.
     *
     * @param password the password to validate
     * @return true if the password meets strength requirements, false otherwise
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        Matcher matcher = PASSWORD_PATTERN.matcher(password);
        return matcher.matches();
    }

    /**
     * Validates if the provided string is a valid URL.
     * 
     * @param url the URL string to validate
     * @return true if the URL is valid, false otherwise
     */
    public static boolean isValidUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        
        try {
            new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks if a string contains only numeric characters.
     * 
     * @param str the string to check
     * @return true if the string contains only digits, false otherwise
     */
    public static boolean isNumeric(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        return str.matches("\\d+");
    }

    /**
     * Checks if a string contains only alphabetic characters.
     * 
     * @param str the string to check
     * @return true if the string contains only letters, false otherwise
     */
    public static boolean isAlphabetic(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        return str.matches("[a-zA-Z]+");
    }

    /**
     * Checks if a string contains only alphanumeric characters.
     * 
     * @param str the string to check
     * @return true if the string contains only letters and digits, false otherwise
     */
    public static boolean isAlphanumeric(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        return str.matches("[a-zA-Z0-9]+");
    }

    /**
     * Validates if a required field is not null or empty.
     * 
     * @param value the value to validate
     * @param fieldName the name of the field being validated
     * @return a list of error messages, empty if validation passes
     */
    public static List<String> validateRequired(Object value, String fieldName) {
        List<String> errors = new ArrayList<>();
        
        if (value == null) {
            errors.add(fieldName + " is required");
        } else if (value instanceof String && ((String) value).trim().isEmpty()) {
            errors.add(fieldName + " cannot be empty");
        } else if (value instanceof Collection && ((Collection<?>) value).isEmpty()) {
            errors.add(fieldName + " cannot be empty");
        }
        
        return errors;
    }

    /**
     * Validates string length constraints.
     * 
     * @param value the string to validate
     * @param fieldName the name of the field being validated
     * @param minLength the minimum allowed length
     * @param maxLength the maximum allowed length
     * @return a list of error messages, empty if validation passes
     */
    public static List<String> validateLength(String value, String fieldName, int minLength, int maxLength) {
        List<String> errors = new ArrayList<>();
        
        if (value == null) {
            errors.add(fieldName + " is required");
            return errors;
        }
        
        int length = value.trim().length();
        
        if (length < minLength) {
            errors.add(fieldName + " must be at least " + minLength + " characters");
        }
        
        if (length > maxLength) {
            errors.add(fieldName + " cannot exceed " + maxLength + " characters");
        }
        
        return errors;
    }

    /**
     * Validates numeric range constraints.
     * 
     * @param value the number to validate
     * @param fieldName the name of the field being validated
     * @param min the minimum allowed value
     * @param max the maximum allowed value
     * @return a list of error messages, empty if validation passes
     */
    public static List<String> validateRange(Number value, String fieldName, Number min, Number max) {
        List<String> errors = new ArrayList<>();
        
        if (value == null) {
            errors.add(fieldName + " is required");
            return errors;
        }
        
        double doubleValue = value.doubleValue();
        double minValue = min.doubleValue();
        double maxValue = max.doubleValue();
        
        if (doubleValue < minValue) {
            errors.add(fieldName + " must be at least " + min);
        }
        
        if (doubleValue > maxValue) {
            errors.add(fieldName + " cannot exceed " + max);
        }
        
        return errors;
    }

    /**
     * Validates a string against a regex pattern.
     * 
     * @param value the string to validate
     * @param fieldName the name of the field being validated
     * @param pattern the regex pattern to match against
     * @param errorMessage the custom error message if validation fails
     * @return a list of error messages, empty if validation passes
     */
    public static List<String> validatePattern(String value, String fieldName, Pattern pattern, String errorMessage) {
        List<String> errors = new ArrayList<>();
        
        if (value == null) {
            errors.add(fieldName + " is required");
            return errors;
        }
        
        if (!pattern.matcher(value).matches()) {
            errors.add(errorMessage != null ? errorMessage : fieldName + " format is invalid");
        }
        
        return errors;
    }

    /**
     * Validates collection size constraints.
     * 
     * @param collection the collection to validate
     * @param fieldName the name of the field being validated
     * @param minSize the minimum allowed size
     * @param maxSize the maximum allowed size
     * @return a list of error messages, empty if validation passes
     */
    public static List<String> validateCollection(Collection<?> collection, String fieldName, int minSize, int maxSize) {
        List<String> errors = new ArrayList<>();
        
        if (collection == null) {
            errors.add(fieldName + " is required");
            return errors;
        }
        
        int size = collection.size();
        
        if (size < minSize) {
            errors.add(fieldName + " must contain at least " + minSize + " items");
        }
        
        if (size > maxSize) {
            errors.add(fieldName + " cannot contain more than " + maxSize + " items");
        }
        
        return errors;
    }
}