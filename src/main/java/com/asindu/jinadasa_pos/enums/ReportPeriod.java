package com.asindu.jinadasa_pos.enums;

import com.asindu.jinadasa_pos.exception.BusinessRuleException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;

/** Weeks run from Monday to Sunday. */
public enum ReportPeriod {
    DAILY, WEEKLY, MONTHLY;

    public static ReportPeriod from(String text) {
        try {
            return valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Choose a daily, weekly or monthly report.");
        }
    }

    public LocalDate firstDay(LocalDate date) {
        return switch (this) {
            case DAILY -> date;
            case WEEKLY -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTHLY -> date.withDayOfMonth(1);
        };
    }

    public LocalDate lastDay(LocalDate date) {
        return switch (this) {
            case DAILY -> date;
            case WEEKLY -> firstDay(date).plusDays(6);
            case MONTHLY -> date.with(TemporalAdjusters.lastDayOfMonth());
        };
    }
}
