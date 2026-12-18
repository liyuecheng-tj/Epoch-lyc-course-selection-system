package com.echo.course.model;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

//表示一个学生，学号是身份，课程编号集合是选课关系，核心方法：enroll，选课并判断是否选过同样的课程

public final class Student {
    public static final int MIN_ID_NUMBER = 2024001;
    public static final int MAX_ID_NUMBER = 2024050;
    private static final int ID_LENGTH = 7;
    private final String id;
    /*final 表示这个集合对象不会被替换，但集合内部仍可通过 enroll/drop 增删*/
    private final Set<String> courseCodes = new LinkedHashSet<>();
    private Student(String id) {
        this.id = id;
    }
    public static Student of(String id) {
        return new Student(checkId(id));
    }

    public static Student restore(String id, Collection<String> courseCodes) {
        Student student = new Student(checkId(id));
        if (courseCodes != null) {
            for (String raw : courseCodes) {
                String code = Course.normalizeCode(raw);
                if (!code.isEmpty()) {
                    student.courseCodes.add(code);
                }
            }
        }
        return student;
    }

    public void enroll(String code) {
        String normalized = checkCode(code);
        if (!courseCodes.add(normalized)) {
            throw new IllegalStateException("已经选过该课程：" + normalized);
        }
    }

    public void drop(String code) {
        String normalized = checkCode(code);
        if (!courseCodes.remove(normalized)) {
            throw new IllegalStateException("没有选过这门课，无法退选：" + normalized);
        }
    }

    public boolean isEnrolled(String code) {
        return courseCodes.contains(Course.normalizeCode(code));
    }

    public Set<String> getCourseCodes() {
        return Collections.unmodifiableSet(courseCodes);
    }
    public String getId() {
        return id;
    }

    public static boolean isValidId(String raw) {
        try {
            checkId(raw);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static String normalizeId(String raw) {
        return raw == null ? "" : raw.trim();
    }
    @Override
    public String toString() {
        return id + "（" + courseCodes.size() + " 门课）";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Student)) {
            return false;
        }
        return id.equals(((Student) obj).id);
    }
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    private static String checkId(String raw) {
        String id = normalizeId(raw);
        if (id.isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }
        if (id.length() != ID_LENGTH) {
            throw new IllegalArgumentException(
                    "学号必须是 " + ID_LENGTH + " 位数字，实际：" + id);
        }
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            // 只认 ASCII 数字：Character.isDigit 会放过全角“２０２４００１”，
            // 而 Integer.parseInt 又能把它转成 2024001，存进去就是一条怪数据
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("学号必须是 " + ID_LENGTH + " 位数字，实际：" + id);
            }
        }
        int number = Integer.parseInt(id);
        if (number < MIN_ID_NUMBER || number > MAX_ID_NUMBER) {
            throw new IllegalArgumentException(
                    "学号必须在 " + MIN_ID_NUMBER + "-" + MAX_ID_NUMBER + " 之间，实际：" + id);
        }
        return id;
    }
    private static String checkCode(String code) {
        String normalized = Course.normalizeCode(code);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("课程编号不能为空");
        }
        return normalized;
    }
}
