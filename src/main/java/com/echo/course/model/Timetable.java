package com.echo.course.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
//按当前选课临时计算出个人课表：关键方法of：构造临时个人课表，是派生视图

public final class Timetable {
    /*同一天内的排序规则：先开始节次，再结束节次，最后课程编号兜底*/
    private static final Comparator<Course> BY_TIME =
            Comparator.comparingInt((Course c) -> c.getTime().getStartPeriod())
                    .thenComparingInt(c -> c.getTime().getEndPeriod())
                    .thenComparing(Course::getCode);
            //EnumMap以枚举为键，内部按数组实现，迭代顺序就是枚举声明顺序，天然是周一到周日；
    private final Map<Weekday, List<Course>> byDay = new EnumMap<>(Weekday.class);
    private int courseCount;
    private double totalCredits;
    private Timetable() {
        // 先把七天都建出来，保证任何一天查询都不会得到 null
        for (Weekday day : Weekday.values()) {
            byDay.put(day, new ArrayList<>());
        }
    }

    public static Timetable of(Collection<Course> courses) {
        Timetable timetable = new Timetable();
        if (courses != null) {
            for (Course course : courses) {
                if (course != null) {
                    timetable.add(course);
                }
            }
        }
        // 构建时排一次，之后每次读取都是现成的有序结果
        for (List<Course> dayCourses : timetable.byDay.values()) {
            dayCourses.sort(BY_TIME);
        }
        return timetable;
    }
    private void add(Course course) {
        byDay.get(course.getTime().getWeekday()).add(course);
        courseCount++;
        totalCredits += course.getCredits();
    }

    public List<Course> getCourses(Weekday day) {
        Objects.requireNonNull(day, "星期不能为空");
        return Collections.unmodifiableList(byDay.get(day));
    }

    public boolean isEmpty() {
        return courseCount == 0;
    }
    public int getCourseCount() {
        return courseCount;
    }
    public double getTotalCredits() {
        return totalCredits;
    }
}
