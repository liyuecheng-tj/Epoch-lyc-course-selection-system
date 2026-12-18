package com.echo.course.service;

import com.echo.course.model.Course;
import com.echo.course.model.Student;
import com.echo.course.model.Timetable;
import com.echo.course.repository.CourseRepository;
import com.echo.course.repository.LoadResult;
import com.echo.course.repository.StudentRepository;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
//打开系统时加载课程与学生、合并警告、清理不存在的课程编号、按学生名单重算人数，并对外提供只读查询和学号登录
//核心方法：open，确保进入业务状态之前，文件是干净的

//选课按“存在 → 容量 → 重复 → 冲突”校验后才提交
//退课只退本人已选，课表每次现算，保存时先写学生再写课程；失败返回结果对象，成功才改变模型
//核心方法：enroll，实现三重校验和提交
public final class EnrollmentService {
    //浏览顺序：学分降序，同分按编号升
    private static final Comparator<Course> BROWSE_ORDER =
            Comparator.comparingDouble(Course::getCredits).reversed()
                    .thenComparing(Course::getCode);
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final Map<String, Student> students = new LinkedHashMap<>();
    //加载与自检过程中产生的问题，交给 ui 显示
    private final List<String> loadWarnings = new ArrayList<>();
    private EnrollmentService(CourseRepository courseRepository, StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }
    public static EnrollmentService open(Path coursesFile, Path studentsFile) {
        CourseRepository courseRepository = new CourseRepository(coursesFile);
        StudentRepository studentRepository = new StudentRepository(studentsFile);
        LoadResult<Course> courseResult = courseRepository.load();
        LoadResult<Student> studentResult = studentRepository.load();
        EnrollmentService service = new EnrollmentService(courseRepository, studentRepository);
        service.loadWarnings.addAll(courseResult.getWarnings());
        service.loadWarnings.addAll(studentResult.getWarnings());
        for (Course course : courseResult.getItems()) {
            service.courses.put(course.getCode(), course);
        }
        for (Student student : studentResult.getItems()) {
            service.students.put(student.getId(), student);
        }
        service.removeUnknownCourseCodes();
        service.recomputeEnrolledCounts();
        return service;
    }
    //加载与自检过程中产生的问题（只读）
    public List<String> getLoadWarnings() {
        return Collections.unmodifiableList(loadWarnings);
    }
    public int getCourseCount() {
        return courses.size();
    }
    public int getStudentCount() {
        return students.size();
    }
    // ---------------- 登录 ----------------
    public Optional<Student> login(String rawId) {
        return Optional.ofNullable(students.get(Student.normalizeId(rawId)));
    }
    // ---------------- 浏览 ----------------
    public List<Course> listCourses() {
        List<Course> copy = new ArrayList<>(courses.values());
        copy.sort(BROWSE_ORDER);
        return Collections.unmodifiableList(copy);
    }
    // ---------------- 选课 ----------------
    public EnrollmentResult enroll(Student student, String rawCode) {
        Objects.requireNonNull(student, "学生不能为空");
        String code = Course.normalizeCode(rawCode);
        Course course = courses.get(code);
        if (course == null) {
            return EnrollmentResult.courseNotFound(normalizeForEcho(rawCode));
        }
        if (!course.hasSpace()) {
            return EnrollmentResult.capacityFull(course);
        }
        if (student.isEnrolled(code)) {
            return EnrollmentResult.alreadyEnrolled(course);
        }
        Course conflict = findConflict(student, course);
        if (conflict != null) {
            return EnrollmentResult.timeConflict(course, conflict);
        }
        // 全部通过，提交
        student.enroll(course.getCode());
        course.incrementEnrolled();
        return EnrollmentResult.enrolled(course);
    }

    public EnrollmentResult drop(Student student, String rawCode) {
        Objects.requireNonNull(student, "学生不能为空");
        String code = Course.normalizeCode(rawCode);
        Course course = courses.get(code);
        if (course == null) {
            return EnrollmentResult.courseNotFound(normalizeForEcho(rawCode));
        }
        if (!student.isEnrolled(code)) {
            return EnrollmentResult.notEnrolled(course);
        }
        student.drop(code);
        course.decrementEnrolled();
        return EnrollmentResult.dropped(course);
    }
    // ---------------- 课表 ----------------
    public Timetable timetable(Student student) {
        Objects.requireNonNull(student, "学生不能为空");
        List<Course> picked = new ArrayList<>();
        for (String code : student.getCourseCodes()) {
            Course course = courses.get(code);
            if (course != null) {
                picked.add(course);
            }
        }
        return Timetable.of(picked);
    }
    // ---------------- 保存 ----------------
    public void saveAll() {
        studentRepository.save(students.values());
        courseRepository.save(courses.values());
    }
    // ---------------- 内部 ----------------
    private void removeUnknownCourseCodes() {
        for (Student student : students.values()) {
            List<String> unknown = new ArrayList<>();
            for (String code : student.getCourseCodes()) {
                if (!courses.containsKey(code)) {
                    unknown.add(code);
                }
            }
            for (String code : unknown) {
                student.drop(code);
                loadWarnings.add("学号 " + student.getId() + " 的选课记录包含不存在的课程 "
                        + code + "，已移除");
            }
        }
    }
    private void recomputeEnrolledCounts() {
        Map<String, Integer> counts = new HashMap<>();
        for (Student student : students.values()) {
            for (String code : student.getCourseCodes()) {
                counts.merge(code, 1, Integer::sum);
            }
        }
        Map<String, Course> rebuilt = new LinkedHashMap<>();
        for (Course old : courses.values()) {
            int actual = counts.getOrDefault(old.getCode(), 0);
            int applied = actual;
            if (actual > old.getCapacity()) {
                applied = old.getCapacity();
                loadWarnings.add("课程 " + old.getCode() + " 有 " + actual + " 人选课，超过容量 "
                        + old.getCapacity() + "，已按容量计");
            } else if (old.getEnrolledCount() != actual) {
                loadWarnings.add("课程 " + old.getCode() + " 的人数快照 " + old.getEnrolledCount()
                        + " 与选课列表 " + actual + " 不一致，已按 " + actual + " 重算");
            }
            rebuilt.put(old.getCode(), Course.restore(old.getCode(), old.getName(),
                    old.getCredits(), old.getTime(), old.getCapacity(), applied));
        }
        courses.clear();
        courses.putAll(rebuilt);
    }
    private Course findConflict(Student student, Course target) {
        for (String code : student.getCourseCodes()) {
            Course taken = courses.get(code);
            if (taken != null && taken.getTime().overlaps(target.getTime())) {
                return taken;
            }
        }
        return null;
    }
    private static String normalizeForEcho(String rawCode) {
        return rawCode == null ? "" : rawCode.trim();
    }
}
