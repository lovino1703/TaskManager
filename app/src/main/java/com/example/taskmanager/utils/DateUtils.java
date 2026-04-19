package com.example.taskmanager.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private static final SimpleDateFormat TIME_FORMAT =
            new SimpleDateFormat("HH:mm", Locale.getDefault());
    private static final SimpleDateFormat DATE_TIME_FORMAT =
            new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private static final SimpleDateFormat DAY_MONTH_FORMAT =
            new SimpleDateFormat("dd MMM", Locale.getDefault());
    private static final SimpleDateFormat FULL_FORMAT =
            new SimpleDateFormat("EEEE, dd/MM/yyyy", new Locale("vi", "VN"));

    public static String formatDate(long millis) {
        if (millis == 0) return "Không có";
        return DATE_FORMAT.format(new Date(millis));
    }

    public static String formatTime(long millis) {
        if (millis == 0) return "";
        return TIME_FORMAT.format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        if (millis == 0) return "Không có";
        return DATE_TIME_FORMAT.format(new Date(millis));
    }

    public static String formatDayMonth(long millis) {
        if (millis == 0) return "";
        return DAY_MONTH_FORMAT.format(new Date(millis));
    }

    public static String formatFull(long millis) {
        if (millis == 0) return "";
        return FULL_FORMAT.format(new Date(millis));
    }

    public static String getRelativeDate(long millis) {
        if (millis == 0) return "Không có hạn";

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(millis);
        target.set(Calendar.HOUR_OF_DAY, 0);
        target.set(Calendar.MINUTE, 0);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);

        long diffDays = (target.getTimeInMillis() - today.getTimeInMillis()) / (24 * 60 * 60 * 1000);

        if (diffDays == 0) return "Hôm nay";
        if (diffDays == 1) return "Ngày mai";
        if (diffDays == -1) return "Hôm qua";
        if (diffDays > 1 && diffDays <= 7) return diffDays + " ngày nữa";
        if (diffDays < -1) return "Quá hạn " + Math.abs(diffDays) + " ngày";

        return formatDate(millis);
    }

    /**
     * Returns [startOfDay, endOfDay] in millis for today.
     */
    public static long[] getTodayRange() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.add(Calendar.DAY_OF_MONTH, 1);
        long end = cal.getTimeInMillis();

        return new long[]{start, end};
    }

    /**
     * Returns [startOfWeek, endOfWeek] in millis.
     */
    public static long[] getWeekRange() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        long start = cal.getTimeInMillis();

        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long end = cal.getTimeInMillis();

        return new long[]{start, end};
    }

    /**
     * Returns [startOfMonth, endOfMonth] in millis.
     */
    public static long[] getMonthRange() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        long start = cal.getTimeInMillis();

        cal.add(Calendar.MONTH, 1);
        long end = cal.getTimeInMillis();

        return new long[]{start, end};
    }

    /**
     * Returns start of specific date in millis.
     */
    public static long getStartOfDay(int year, int month, int dayOfMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, dayOfMonth, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Returns end of specific date in millis.
     */
    public static long getEndOfDay(int year, int month, int dayOfMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, dayOfMonth, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    /**
     * Check if two timestamps are on the same day.
     */
    public static boolean isSameDay(long millis1, long millis2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(millis1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTimeInMillis(millis2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    public static long getStartOfDayMillis() {
        return getTodayRange()[0];
    }
}
