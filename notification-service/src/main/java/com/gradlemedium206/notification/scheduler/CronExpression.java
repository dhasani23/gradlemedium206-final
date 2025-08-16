package com.gradlemedium206.notification.scheduler;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Basic implementation of CronExpression for scheduling functionality
 * until Spring Framework 5.3 (where it was introduced)
 */
public class CronExpression {

    private static final Pattern CRON_PATTERN = Pattern.compile(
        "^(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)$"
    );

    private final String expression;
    private final List<Integer> seconds;
    private final List<Integer> minutes;
    private final List<Integer> hours;
    private final List<Integer> daysOfMonth;
    private final List<Integer> months;
    private final List<Integer> daysOfWeek;
    
    private CronExpression(String expression) {
        this.expression = expression;
        
        Matcher matcher = CRON_PATTERN.matcher(expression);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid cron expression format: " + expression);
        }
        
        this.seconds = parseField(matcher.group(1), 0, 59);
        this.minutes = parseField(matcher.group(2), 0, 59);
        this.hours = parseField(matcher.group(3), 0, 23);
        this.daysOfMonth = parseField(matcher.group(4), 1, 31);
        this.months = parseField(matcher.group(5), 1, 12);
        this.daysOfWeek = parseField(matcher.group(6), 1, 7);
    }
    
    public static CronExpression parse(String expression) {
        return new CronExpression(expression);
    }
    
    public LocalDateTime next(LocalDateTime dateTime) {
        LocalDateTime next = dateTime.plusSeconds(1).withNano(0);
        
        while (true) {
            if (!months.contains(next.getMonthValue())) {
                next = next.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0)
                        .plusMonths(1);
                continue;
            }
            
            boolean dayOfMonthMatch = daysOfMonth.contains(next.getDayOfMonth());
            boolean dayOfWeekMatch = daysOfWeek.contains(next.getDayOfWeek().getValue());
            
            // If DOM is specified as * and DOW is specified
            if (daysOfMonth.size() == 31 && daysOfWeek.size() < 7) {
                dayOfMonthMatch = dayOfWeekMatch;
            }
            // If DOW is specified as * and DOM is specified
            else if (daysOfWeek.size() == 7 && daysOfMonth.size() < 31) {
                dayOfWeekMatch = dayOfMonthMatch;
            }
            // Otherwise, either DOM or DOW must match
            
            if (!(dayOfMonthMatch || dayOfWeekMatch)) {
                next = next.plusDays(1).withHour(0).withMinute(0).withSecond(0);
                continue;
            }
            
            if (!hours.contains(next.getHour())) {
                next = next.plusHours(1).withMinute(0).withSecond(0);
                continue;
            }
            
            if (!minutes.contains(next.getMinute())) {
                next = next.plusMinutes(1).withSecond(0);
                continue;
            }
            
            if (!seconds.contains(next.getSecond())) {
                next = next.plusSeconds(1);
                continue;
            }
            
            return next;
        }
    }
    
    private List<Integer> parseField(String field, int min, int max) {
        List<Integer> values = new ArrayList<>();
        
        if (field.equals("*")) {
            for (int i = min; i <= max; i++) {
                values.add(i);
            }
            return values;
        }
        
        String[] parts = field.split(",");
        for (String part : parts) {
            if (part.contains("-")) {
                String[] range = part.split("-");
                int start = Integer.parseInt(range[0]);
                int end = Integer.parseInt(range[1]);
                
                for (int i = start; i <= end; i++) {
                    values.add(i);
                }
            } else if (part.contains("/")) {
                String[] step = part.split("/");
                int stepSize = Integer.parseInt(step[1]);
                int start = step[0].equals("*") ? min : Integer.parseInt(step[0]);
                
                for (int i = start; i <= max; i += stepSize) {
                    values.add(i);
                }
            } else {
                values.add(Integer.parseInt(part));
            }
        }
        
        return values;
    }
    
    public String getExpression() {
        return expression;
    }
}