package com.erp.system.common.util;


import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateUtils {
	
	private DateUtils() {
		
	}

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy").withLocale(Locale.ENGLISH);

    public static LocalDate convertStringToLocalDate(String dateString) {
        return LocalDate.parse(dateString, formatter);
    }

    public static Instant getCurrentTimestamp() {
        return Instant.now();
    }

    public static LocalDateTime getCurrentUtcTime() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    public static String getCurrentMonthYear() {
        return YearMonth.now().format(monthYearFormatter);
    }

    public static String getPreviousMonthYear() {

        LocalDate currentDate = LocalDate.now();
        LocalDate previousMonthDate = currentDate.minusMonths(1);

        return previousMonthDate.format(monthYearFormatter);
    }

    public static String convertInstantToString(Instant instant) {
        // Convert Instant to ZonedDateTime using Asia/Kolkata timezone
        ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("Asia/Kolkata"));

        // Define the desired date-time format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy, hh:mm a");

        // Format the ZonedDateTime to the desired string format
        return zonedDateTime.format(formatter).toUpperCase();
    }

    public static String convertLocalDateTimeToString(LocalDateTime localDateTime) {
        // Convert LocalDateTime to ZonedDateTime using Asia/Kolkata timezone
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.of("Asia/Kolkata"));

        // Define the desired date-time format with AM/PM in uppercase
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy, hh:mm a");

        // Format the ZonedDateTime to the desired string format and convert AM/PM to uppercase
        return zonedDateTime.format(formatter).replace("am", "AM").replace("pm", "PM");
    }

}