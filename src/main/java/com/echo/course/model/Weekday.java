package com.echo.course.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
/*创建星期枚举，核心方法of，字符串返回weekday状态枚举*/
public enum Weekday {
    MONDAY(1, "周一", "星期一"),
    TUESDAY(2, "周二", "星期二"),
    WEDNESDAY(3, "周三", "星期三"),
    THURSDAY(4, "周四", "星期四"),
    FRIDAY(5, "周五", "星期五"),
    SATURDAY(6, "周六", "星期六"),
    SUNDAY(7, "周日", "星期日", "周天", "星期天");

    private final int number;
    private final String label;
    private final String[] aliases;

    private static final Map<String, Weekday> LOOKUP;
    static {
        Map<String, Weekday> map = new HashMap<>();
        for (Weekday day : values()) {
            map.put(day.label, day);
            for (String alias : day.aliases) {
                map.put(alias, day);
            }
        }
        // 包成只读，防止外部往这张表里塞东西
        LOOKUP = Collections.unmodifiableMap(map);
    }
    Weekday(int number, String label, String... aliases) {
        this.number = number;
        this.label = label;
        this.aliases = aliases;
    }

    public static Weekday of(String text) {
        if (text == null) {
            throw new IllegalArgumentException("星期不能为空");
        }
        String key = text.trim();
        if (key.isEmpty()) {
            throw new IllegalArgumentException("星期不能为空");
        }
        Weekday day = LOOKUP.get(key);
        if (day == null) {
            throw new IllegalArgumentException("无法识别的星期：\"" + key + "\"，应为 周一 ~ 周日");
        }
        return day;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
