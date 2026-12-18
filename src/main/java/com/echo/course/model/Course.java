package com.echo.course.model;

import java.util.Locale;
import java.util.Objects;
/*管一门课的静态信息：编号、名称、学分、上课时间、容量，关键方法：incrementEnrolled，判断课程是否已满*/

public final class Course {
    public static final double MIN_CREDITS = 1.0;
    public static final double MAX_CREDITS = 4.0;
    public static final double CREDIT_STEP = 0.5;
    public static final int MIN_CAPACITY = 30;
    public static final int MAX_CAPACITY = 60;
    private final String code;
    private final String name;
    private final double credits;
    private final TimeSlot time;
    private final int capacity;
    //整个类里唯一的可变字段，只能通过 incrementEnrolled / decrementEnrolled 修改
    private int enrolledCount;
    private Course(String code, String name, double credits, TimeSlot time,
                   int capacity, int enrolledCount) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.time = time;
        this.capacity = capacity;
        this.enrolledCount = enrolledCount;
    }
    public static Course of(String code, String name, double credits, TimeSlot time, int capacity) {
        return build(code, name, credits, time, capacity, 0);
    }

    public static Course restore(String code, String name, double credits,
                                 TimeSlot time, int capacity, int enrolledCount) {
        return build(code, name, credits, time, capacity, enrolledCount);
    }
    private static Course build(String code, String name, double credits,
                                TimeSlot time, int capacity, int enrolledCount) {
        String normalizedCode = normalizeCode(code);
        if (normalizedCode.isEmpty()) {
            throw new IllegalArgumentException("课程编号不能为空");
        }
        String checkedName = checkName(name);
        Objects.requireNonNull(time, "上课时间不能为空");
        checkCredits(credits);
        checkCapacity(capacity);
        if (enrolledCount < 0 || enrolledCount > capacity) {
            throw new IllegalArgumentException(
                    "已选人数必须在 0-" + capacity + " 之间，实际：" + enrolledCount);
        }
        return new Course(normalizedCode, checkedName, credits, time, capacity, enrolledCount);
    }

    public static String normalizeCode(String raw) {
        return raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
    }

    public boolean hasSpace() {
        return enrolledCount < capacity;
    }

    public boolean isFull() {
        return !hasSpace();
    }

    public void incrementEnrolled() {
        if (isFull()) {
            throw new IllegalStateException(
                    "课程已满，不能再加人：" + code + "（" + enrolledCount + "/" + capacity + "）");
        }
        enrolledCount++;
    }

    public void decrementEnrolled() {
        if (enrolledCount <= 0) {
            throw new IllegalStateException("已选人数已经是 0，不能再减：" + code);
        }
        enrolledCount--;
    }
    public String getCode() {
        return code;
    }
    public String getName() {
        return name;
    }
    public double getCredits() {
        return credits;
    }
    public TimeSlot getTime() {
        return time;
    }
    public int getCapacity() {
        return capacity;
    }
    public int getEnrolledCount() {
        return enrolledCount;
    }
    @Override
    public String toString() {
        return code + " " + name + " " + String.format(Locale.ROOT, "%.1f", credits)
                + "学分 " + time.format() + " " + enrolledCount + "/" + capacity;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Course)) {
            return false;
        }
        Course other = (Course) obj;
        return code.equals(other.code);
    }
    @Override
    public int hashCode() {
        return code.hashCode();
    }
    private static String checkName(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        String checked = raw.trim();
        if (checked.isEmpty()) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        if (checked.indexOf(',') >= 0) {
            throw new IllegalArgumentException("课程名称不能包含英文逗号：" + checked);
        }
        return checked;
    }
    private static void checkCredits(double credits) {
        // NaN 与 Infinity 必须先拦：NaN 和任何数比较都是 false，会一路混过下面的区间判断
        if (!Double.isFinite(credits)) {
            throw new IllegalArgumentException("学分必须是有限数字，实际：" + credits);
        }
        if (credits < MIN_CREDITS || credits > MAX_CREDITS) {
            throw new IllegalArgumentException(
                    String.format(Locale.ROOT, "学分必须在 %.1f-%.1f 之间，实际：%.1f",
                            MIN_CREDITS, MAX_CREDITS, credits));
        }
        double steps = credits / CREDIT_STEP;
        if (Math.abs(steps - Math.rint(steps)) > 1e-9) {
            throw new IllegalArgumentException(
                    String.format(Locale.ROOT, "学分必须是 %.1f 的整数倍，实际：%.1f",
                            CREDIT_STEP, credits));
        }
    }
    private static void checkCapacity(int capacity) {
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException(
                    "容量必须在 " + MIN_CAPACITY + "-" + MAX_CAPACITY + " 之间，实际：" + capacity);
        }
    }
}
