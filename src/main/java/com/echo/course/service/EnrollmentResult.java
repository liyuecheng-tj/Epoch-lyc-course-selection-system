package com.echo.course.service;

import com.echo.course.model.Course;
//一次选课或退课的业务结果：不可变地保存状态、涉及的课程、冲突课程和原始输入，工厂方法保证每种状态携带正确的信息
// 把“成功/失败原因 + 涉及的课程 + 冲突课程 + 原始输入”作为一个不可变对象从 service 交给 UI

public final class EnrollmentResult {
    public enum Status {
        ENROLLED,
        DROPPED,
        COURSE_NOT_FOUND,
        CAPACITY_FULL,
        ALREADY_ENROLLED,
        TIME_CONFLICT,
        NOT_ENROLLED;
        public boolean isSuccess() {
            return this == ENROLLED || this == DROPPED;
        }
    }
    private final Status status;
    private final Course course;
    private final Course conflict;
    private final String requestedCode;
    private EnrollmentResult(Status status, Course course, Course conflict, String requestedCode) {
        this.status = status;
        this.course = course;
        this.conflict = conflict;
        this.requestedCode = requestedCode;
    }
    // ---- 工厂方法：由 EnrollmentService 调用（同包） ----
    static EnrollmentResult enrolled(Course course) {
        return new EnrollmentResult(Status.ENROLLED, course, null, course.getCode());
    }
    static EnrollmentResult dropped(Course course) {
        return new EnrollmentResult(Status.DROPPED, course, null, course.getCode());
    }
    static EnrollmentResult courseNotFound(String requestedCode) {
        return new EnrollmentResult(Status.COURSE_NOT_FOUND, null, null, requestedCode);
    }
    static EnrollmentResult capacityFull(Course course) {
        return new EnrollmentResult(Status.CAPACITY_FULL, course, null, course.getCode());
    }
    static EnrollmentResult alreadyEnrolled(Course course) {
        return new EnrollmentResult(Status.ALREADY_ENROLLED, course, null, course.getCode());
    }
    static EnrollmentResult timeConflict(Course course, Course conflict) {
        return new EnrollmentResult(Status.TIME_CONFLICT, course, conflict, course.getCode());
    }
    static EnrollmentResult notEnrolled(Course course) {
        return new EnrollmentResult(Status.NOT_ENROLLED, course, null, course.getCode());
    }
    // ---- 读取 ----
    public Status getStatus() {
        return status;
    }
    public boolean isSuccess() {
        return status.isSuccess();
    }
    //目标课程；课程编号不存在时为 null
    public Course getCourse() {
        return course;
    }
    //冲突的已选课程；只有时间冲突时非 null
    public Course getConflict() {
        return conflict;
    }
    //用户输入的原始编号（已去首尾空白）
    public String getRequestedCode() {
        return requestedCode;
    }
    //操作完成后的选课人数；没有涉及课程时返回 -1
    public int getEnrolledCount() {
        return course == null ? -1 : course.getEnrolledCount();
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(status.name());
        if (course != null) {
            sb.append(' ').append(course.getCode());
        } else if (requestedCode != null) {
            sb.append(" \"").append(requestedCode).append('"');
        }
        if (conflict != null) {
            sb.append(" conflict=").append(conflict.getCode());
        }
        return sb.toString();
    }
}