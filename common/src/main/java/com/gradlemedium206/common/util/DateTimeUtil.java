package com.gradlemedium206.common.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time operations, formatting, parsing, and timezone handling.
 * Provides methods for common date/time operations used across the application.
 */
public class DateTimeUtil {

    /**
     * Default date format pattern (yyyy-MM-dd)
     */
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    
    /**
     * Default datetime format pattern (yyyy-MM-dd HH:mm:ss)
     */
    public static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * Default time format pattern (HH:mm:ss)
     */
    public static final String DEFAULT_TIME_FORMAT = "HH:mm:ss";
    
    /**
     * UTC timezone identifier
     */
    public static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    
    // Private constructor to prevent instantiation
    private DateTimeUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * Formats a LocalDate to string using default format (yyyy-MM-dd)
     *
     * @param date the date to format
     * @return the formatted date string, or null if input is null
     */
    public static String formatDate(LocalDate date) {
        return formatDate(date, DEFAULT_DATE_FORMAT);
    }
    
    /**
     * Formats a LocalDate to string using custom pattern
     *
     * @param date the date to format
     * @param pattern the pattern to use for formatting
     * @return the formatted date string, or null if input is null
     * @throws IllegalArgumentException if the pattern is invalid
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null) {
            return null;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return date.format(formatter);
    }
    
    /**
     * Formats a LocalDateTime to string using default format (yyyy-MM-dd HH:mm:ss)
     *
     * @param dateTime the datetime to format
     * @return the formatted datetime string, or null if input is null
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return formatDateTime(dateTime, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * Formats a LocalDateTime to string using custom pattern
     *
     * @param dateTime the datetime to format
     * @param pattern the pattern to use for formatting
     * @return the formatted datetime string, or null if input is null
     * @throws IllegalArgumentException if the pattern is invalid
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            return null;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return dateTime.format(formatter);
    }
    
    /**
     * Parses a date string using default format (yyyy-MM-dd)
     *
     * @param dateString the date string to parse
     * @return the parsed LocalDate
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDate parseDate(String dateString) {
        return parseDate(dateString, DEFAULT_DATE_FORMAT);
    }
    
    /**
     * Parses a date string using custom pattern
     *
     * @param dateString the date string to parse
     * @param pattern the pattern to use for parsing
     * @return the parsed LocalDate
     * @throws DateTimeParseException if the string cannot be parsed
     * @throws IllegalArgumentException if the pattern is invalid
     */
    public static LocalDate parseDate(String dateString, String pattern) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDate.parse(dateString, formatter);
    }
    
    /**
     * Parses a datetime string using default format (yyyy-MM-dd HH:mm:ss)
     *
     * @param dateTimeString the datetime string to parse
     * @return the parsed LocalDateTime
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDateTime parseDateTime(String dateTimeString) {
        return parseDateTime(dateTimeString, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * Parses a datetime string using custom pattern
     *
     * @param dateTimeString the datetime string to parse
     * @param pattern the pattern to use for parsing
     * @return the parsed LocalDateTime
     * @throws DateTimeParseException if the string cannot be parsed
     * @throws IllegalArgumentException if the pattern is invalid
     */
    public static LocalDateTime parseDateTime(String dateTimeString, String pattern) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            return null;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDateTime.parse(dateTimeString, formatter);
    }
    
    /**
     * Converts LocalDateTime from specified zone to UTC
     *
     * @param localDateTime the local date time in the specified zone
     * @param fromZone the source time zone
     * @return the converted ZonedDateTime in UTC
     */
    public static ZonedDateTime convertToUtc(LocalDateTime localDateTime, ZoneId fromZone) {
        if (localDateTime == null || fromZone == null) {
            return null;
        }
        
        ZonedDateTime zonedDateTime = localDateTime.atZone(fromZone);
        return zonedDateTime.withZoneSameInstant(UTC_ZONE);
    }
    
    /**
     * Converts UTC LocalDateTime to specified zone
     *
     * @param utcDateTime the UTC date time
     * @param toZone the target time zone
     * @return the converted ZonedDateTime in the target zone
     */
    public static ZonedDateTime convertFromUtc(LocalDateTime utcDateTime, ZoneId toZone) {
        if (utcDateTime == null || toZone == null) {
            return null;
        }
        
        ZonedDateTime utcZoned = utcDateTime.atZone(UTC_ZONE);
        return utcZoned.withZoneSameInstant(toZone);
    }
    
    /**
     * Gets current datetime in UTC
     *
     * @return the current datetime in UTC
     */
    public static LocalDateTime getCurrentUtcDateTime() {
        return LocalDateTime.now(UTC_ZONE);
    }
    
    /**
     * Validates if a date string matches the given pattern
     *
     * @param dateString the date string to validate
     * @param pattern the pattern to validate against
     * @return true if valid, false otherwise
     */
    public static boolean isValidDateFormat(String dateString, String pattern) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return false;
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            // Try to parse and format back to test validity
            LocalDate date = LocalDate.parse(dateString, formatter);
            String formatted = date.format(formatter);
            
            // Extra validation to ensure formatting and parsing are symmetric
            // This handles cases like parsing "2023-02-31" which would be adjusted to "2023-03-03"
            return dateString.equals(formatted);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Calculates the number of days between two dates
     *
     * @param startDate the start date
     * @param endDate the end date
     * @return the number of days between the dates
     * @throws IllegalArgumentException if start date is after end date
     */
    public static long getDaysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    /**
     * Adds specified number of days to a date
     *
     * @param date the base date
     * @param days the number of days to add (can be negative)
     * @return the resulting date
     */
    public static LocalDate addDays(LocalDate date, long days) {
        if (date == null) {
            return null;
        }
        
        return date.plusDays(days);
    }
    
    // TODO: Add support for handling different calendar systems
    // FIXME: Consider thread-safety for shared formatters in high-concurrency scenarios
}