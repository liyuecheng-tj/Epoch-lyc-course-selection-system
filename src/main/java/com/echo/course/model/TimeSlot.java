package com.echo.course.model;

import java.util.Objects;
/*用于判断课程是否冲突，核心方法overlap*/
public final class TimeSlot {

    public static final int MIN_PERIOD = 1;
    public static final int MAX_PERIOD = 8;
    private final Weekday weekday;
    private final int startPeriod;
    private final int endPeriod;
    private TimeSlot(Weekday weekday, int startPeriod, int endPeriod) {
        this.weekday = weekday;
        this.startPeriod = startPeriod;
        this.endPeriod = endPeriod;
    }

    public static TimeSlot of(Weekday weekday, int startPeriod, int endPeriod) {
        Objects.requireNonNull(weekday, "星期不能为空");
        checkPeriod(startPeriod, "开始节次");
        checkPeriod(endPeriod, "结束节次");
        if (startPeriod > endPeriod) {
            throw new IllegalArgumentException(
                    "开始节次不能大于结束节次：" + startPeriod + "-" + endPeriod);
        }
        return new TimeSlot(weekday, startPeriod, endPeriod);
    }

    public static TimeSlot parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("上课时间不能为空");
        }
        String s = text.trim();
        // 1. 定位“第”，它左边是星期，右边是节次
        int di = s.indexOf('第');
        if (di <= 0) {
            throw new IllegalArgumentException(
                    "上课时间格式应为 周X第X-X节（如 周一第3-4节），实际：" + s);
        }
        String dayPart = s.substring(0, di).trim();
        String periodPart = s.substring(di + 1).trim();
        // 2. 星期交给 Weekday 解析，它已经处理好别名与错误提示
        Weekday weekday = Weekday.of(dayPart);
        // 3. 去掉结尾可省略的“节”
        if (periodPart.endsWith("节")) {
            periodPart = periodPart.substring(0, periodPart.length() - 1).trim();
        }
        // 4. 在第一个连字符处切成开始、结束两段，并确认只有一段分隔
        int dash = indexOfSeparator(periodPart);
        if (dash < 0) {
            throw new IllegalArgumentException(
                    "节次格式应为 X-X（如 3-4），实际：" + periodPart);
        }
        String startText = periodPart.substring(0, dash).trim();
        String endText = periodPart.substring(dash + 1).trim();
        if (indexOfSeparator(endText) >= 0) {
            throw new IllegalArgumentException(
                    "节次格式应为 X-X（如 3-4），实际：" + periodPart);
        }
        // 5. 转数字后再走一遍 of() 的校验，避免两套规则
        int start = parsePeriod(startText, "开始节次");
        int end = parsePeriod(endText, "结束节次");
        return of(weekday, start, end);
    }

    public boolean overlaps(TimeSlot other) {
        Objects.requireNonNull(other, "比较对象不能为空");
        return this.weekday == other.weekday
                && Math.max(this.startPeriod, other.startPeriod)
                <= Math.min(this.endPeriod, other.endPeriod);
    }
    public Weekday getWeekday() {
        return weekday;
    }
    public int getStartPeriod() {
        return startPeriod;
    }
    public int getEndPeriod() {
        return endPeriod;
    }

    public String format() {
        return weekday.getLabel() + "第" + startPeriod + "-" + endPeriod + "节";
    }
    @Override
    public String toString() {
        return format();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TimeSlot)) {
            return false;
        }
        TimeSlot other = (TimeSlot) obj;
        return weekday == other.weekday
                && startPeriod == other.startPeriod
                && endPeriod == other.endPeriod;
    }
    @Override
    public int hashCode() {
        return Objects.hash(weekday, startPeriod, endPeriod);
    }
    private static int indexOfSeparator(String text) {
        int halfWidth = text.indexOf('-');
        int fullWidth = text.indexOf('－');
        if (halfWidth < 0) {
            return fullWidth;
        }
        if (fullWidth < 0) {
            return halfWidth;
        }
        return Math.min(halfWidth, fullWidth);
    }
    private static int parsePeriod(String text, String fieldName) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException("节次不能为空：" + fieldName);
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "节次必须是数字，实际：" + fieldName + "=\"" + text + "\"");
        }
    }
    private static void checkPeriod(int period, String fieldName) {
        if (period < MIN_PERIOD || period > MAX_PERIOD) {
            throw new IllegalArgumentException(
                    fieldName + "必须在 " + MIN_PERIOD + "-" + MAX_PERIOD + " 之间，实际：" + period);
        }
    }
}