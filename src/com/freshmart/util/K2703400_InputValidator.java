package com.freshmart.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

public final class K2703400_InputValidator {
    private static final String NIC_REGEX   = "^\\d{9,}$";
    private static final String EMAIL_REGEX = "^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_REGEX = "^\\d{10}$";

    // Centralized list of valid slots
    public static final List<String> VALID_TIME_SLOTS = Arrays.asList(
            "09:00-12:00",
            "12:00-15:00",
            "15:00-18:00",
            "18:00-21:00"
    );

    private K2703400_InputValidator() {}

    public static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    public static String requireValidNic(String nic) {
        requireNonBlank(nic, "NIC");
        if (!nic.matches(NIC_REGEX))
            throw new IllegalArgumentException("Invalid NIC format. Please enter at least 9 digits.");
        return nic.trim();
    }

    public static String requireValidEmail(String email) {
        requireNonBlank(email, "Email");
        if (!email.matches(EMAIL_REGEX))
            throw new IllegalArgumentException("Invalid email format.");
        return email.trim();
    }

    public static String requireValidPhone(String phone) {
        requireNonBlank(phone, "Contact number");
        if (!phone.matches(PHONE_REGEX))
            throw new IllegalArgumentException("Invalid contact number. Expected 10 digits.");
        return phone.trim();
    }

    // FIX: Validates against the actual list
    public static String requireValidTimeSlot(String slot) {
        requireNonBlank(slot, "Delivery time slot");
        String s = slot.trim();
        if (!VALID_TIME_SLOTS.contains(s))
            throw new IllegalArgumentException("Invalid time slot. Choose one of: " + String.join(", ", VALID_TIME_SLOTS));
        return s;
    }

    public static LocalDate parseDate(String text) {
        try { return LocalDate.parse(text); }
        catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date. Use YYYY-MM-DD.");
        }
    }

    public static int parsePositiveInt(String text, String field) {
        try {
            int v = Integer.parseInt(text.trim());
            if (v <= 0) throw new IllegalArgumentException(field + " must be positive.");
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a number.");
        }
    }

    public static double parsePositiveDouble(String text, String field) {
        try {
            double v = Double.parseDouble(text.trim());
            if (v <= 0) throw new IllegalArgumentException(field + " must be positive.");
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a number.");
        }
    }
}