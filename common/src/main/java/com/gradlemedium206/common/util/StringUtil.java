package com.gradlemedium206.common.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Utility class for string manipulation, validation, formatting, and common string operations.
 * This class provides helper methods for frequently needed string operations
 * throughout the application.
 */
public final class StringUtil {

    /**
     * Constant for empty string
     */
    public static final String EMPTY_STRING = "";
    
    /**
     * Default delimiter for string operations
     */
    public static final String DEFAULT_DELIMITER = ",";
    
    // Character sets for random string generation
    private static final String ALPHA_NUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    
    // Private constructor to prevent instantiation
    private StringUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * Checks if string is null, empty or contains only whitespace.
     *
     * @param str the string to check
     * @return true if string is null, empty or contains only whitespace
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Checks if string is not null, not empty and contains non-whitespace characters.
     *
     * @param str the string to check
     * @return true if string is not null, not empty and contains non-whitespace characters
     */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }
    
    /**
     * Checks if string is null or empty.
     *
     * @param str the string to check
     * @return true if string is null or empty
     */
    public static boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }
    
    /**
     * Checks if string is not null and not empty.
     *
     * @param str the string to check
     * @return true if string is not null and not empty
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    /**
     * Returns default string if input is blank.
     *
     * @param str the string to check
     * @param defaultStr the default string to return if str is blank
     * @return the input string if not blank, otherwise the default string
     */
    public static String defaultIfBlank(String str, String defaultStr) {
        return isBlank(str) ? defaultStr : str;
    }
    
    /**
     * Returns default string if input is empty.
     *
     * @param str the string to check
     * @param defaultStr the default string to return if str is empty
     * @return the input string if not empty, otherwise the default string
     */
    public static String defaultIfEmpty(String str, String defaultStr) {
        return isEmpty(str) ? defaultStr : str;
    }
    
    /**
     * Capitalizes the first character of the string.
     *
     * @param str the string to capitalize
     * @return the capitalized string, or null if input is null
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        if (str.length() == 1) {
            return str.toUpperCase();
        }
        
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
    
    /**
     * Converts string to camelCase format.
     * Example: "hello world" becomes "helloWorld"
     *
     * @param str the string to convert
     * @return the camelCase formatted string
     */
    public static String camelCase(String str) {
        if (isBlank(str)) {
            return EMPTY_STRING;
        }
        
        // Split by common delimiters
        String[] words = str.trim().split("[\\s_\\-]+");
        StringBuilder result = new StringBuilder(words[0].toLowerCase());
        
        // Capitalize each word after the first one
        for (int i = 1; i < words.length; i++) {
            if (!words[i].isEmpty()) {
                result.append(capitalize(words[i].toLowerCase()));
            }
        }
        
        return result.toString();
    }
    
    /**
     * Converts string to kebab-case format.
     * Example: "HelloWorld" becomes "hello-world"
     *
     * @param str the string to convert
     * @return the kebab-case formatted string
     */
    public static String kebabCase(String str) {
        if (isBlank(str)) {
            return EMPTY_STRING;
        }
        
        // Replace camelCase boundaries with hyphens
        String result = str.replaceAll("([a-z0-9])([A-Z])", "$1-$2");
        
        // Replace common delimiters with hyphens
        result = result.replaceAll("[\\s_]+", "-");
        
        // Remove consecutive hyphens
        result = result.replaceAll("-+", "-");
        
        return result.toLowerCase().trim();
    }
    
    /**
     * Converts string to snake_case format.
     * Example: "HelloWorld" becomes "hello_world"
     *
     * @param str the string to convert
     * @return the snake_case formatted string
     */
    public static String snakeCase(String str) {
        if (isBlank(str)) {
            return EMPTY_STRING;
        }
        
        // Replace camelCase boundaries with underscores
        String result = str.replaceAll("([a-z0-9])([A-Z])", "$1_$2");
        
        // Replace common delimiters with underscores
        result = result.replaceAll("[\\s\\-]+", "_");
        
        // Remove consecutive underscores
        result = result.replaceAll("_+", "_");
        
        return result.toLowerCase().trim();
    }
    
    /**
     * Joins list of strings with delimiter.
     *
     * @param elements the list of strings to join
     * @param delimiter the delimiter to use between elements
     * @return the joined string
     */
    public static String join(List<String> elements, String delimiter) {
        if (elements == null || elements.isEmpty()) {
            return EMPTY_STRING;
        }
        
        String actualDelimiter = isEmpty(delimiter) ? DEFAULT_DELIMITER : delimiter;
        
        // Filter out null values and join
        return elements.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.joining(actualDelimiter));
    }
    
    /**
     * Splits string by delimiter into list.
     *
     * @param str the string to split
     * @param delimiter the delimiter to split by
     * @return list of split strings
     */
    public static List<String> split(String str, String delimiter) {
        List<String> result = new ArrayList<>();
        
        if (isEmpty(str)) {
            return result;
        }
        
        String actualDelimiter = isEmpty(delimiter) ? DEFAULT_DELIMITER : delimiter;
        
        // Split the string and add non-empty parts to the result
        for (String part : str.split(Pattern.quote(actualDelimiter))) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        
        return result;
    }
    
    /**
     * Truncates string to maximum length.
     *
     * @param str the string to truncate
     * @param maxLength the maximum length
     * @return the truncated string
     */
    public static String truncate(String str, int maxLength) {
        return truncate(str, maxLength, "...");
    }
    
    /**
     * Truncates string to maximum length with suffix.
     *
     * @param str the string to truncate
     * @param maxLength the maximum length
     * @param suffix the suffix to append if truncated
     * @return the truncated string with suffix
     */
    public static String truncate(String str, int maxLength, String suffix) {
        if (isEmpty(str) || maxLength <= 0 || str.length() <= maxLength) {
            return str;
        }
        
        String actualSuffix = suffix != null ? suffix : "";
        int truncateLength = Math.max(0, maxLength - actualSuffix.length());
        
        return str.substring(0, truncateLength) + actualSuffix;
    }
    
    /**
     * Removes special characters from string.
     * Only keeps alphanumeric characters and spaces.
     *
     * @param str the string to process
     * @return the string without special characters
     */
    public static String removeSpecialCharacters(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        // Remove all non-alphanumeric characters except spaces
        return str.replaceAll("[^a-zA-Z0-9\\s]", "");
    }
    
    /**
     * Generates a random alphanumeric string of specified length.
     *
     * @param length the length of the string to generate
     * @return the generated random string
     * @throws IllegalArgumentException if length is less than 1
     */
    public static String generateRandomString(int length) {
        if (length < 1) {
            throw new IllegalArgumentException("Length must be positive");
        }
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomIndex = RANDOM.nextInt(ALPHA_NUMERIC.length());
            sb.append(ALPHA_NUMERIC.charAt(randomIndex));
        }
        
        return sb.toString();
    }
    
    // TODO: Add support for custom character sets in random string generation
    // FIXME: Join method doesn't handle null elements properly, consider using a more robust approach
}