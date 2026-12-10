package com.minimarket;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class ConsoleDateFormats {
    // Lab 3 - bài 3 - (b) dùng một formatter CONSOLE duy nhất
    // DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(STRICT), parse
    // ngày người dùng nhập, bắt DateTimeParseException;
    public static final DateTimeFormatter CONSOLE_DATE_FORMATTER = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT); // STRICT: kt format, ngày thật

    public static String format(LocalDate date) {
        // .format ngày giống PHP
        return date == null ? "" : date.format(CONSOLE_DATE_FORMATTER);
    }
}
