package com.stocktrader.domain.utility;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DateTimeUtils {
    private DateTimeUtils() {}

    private static final DateTimeFormatter DEFAULT_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Seoul");

    public static LocalDateTime parseToLocalDateTime(String dt) {
        return LocalDateTime.parse(dt, DEFAULT_DATETIME_FORMAT);
    }

    public static Instant parseToInstant(String dt) {
        return parseToLocalDateTime(dt).atZone(DEFAULT_ZONE).toInstant();
    }
}
