package com.echo.course.ui;
import com.echo.course.model.Course;
import com.echo.course.model.TimeSlot;
import com.echo.course.model.Timetable;
import com.echo.course.model.Weekday;
import com.echo.course.service.EnrollmentResult;
import com.echo.course.util.TextTable;
import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
//项目所有屏幕输出的集中地,读取业务对象和 EnrollmentResult 状态，生成中文文本，不修改数据
//核心方法：showEnrollResult，输出不同状态下的回复

public final class ConsoleView {
    private final PrintStream out;
    public ConsoleView() {
        this(System.out);
    }
    public ConsoleView(PrintStream out) {
        this.out = out;
    }
    // ---------------- 启动与菜单 ----------------
    public void showStartup(int courseCount, int studentCount, List<String> warnings) {
        out.println("========================================");
        out.println("            学 生 选 课 系 统");
        out.println("========================================");
        out.println("已加载 " + courseCount + " 门课程、" + studentCount + " 名学生");
        if (!warnings.isEmpty()) {
            out.println();
            out.println("启动提示：");
            for (String warning : warnings) {
                out.println("  · " + warning);
            }
        }
        out.println();
    }
    public void showMainMenu() {
        out.println("===== 学生选课系统 =====");
        out.println("1. 登录");
        out.println("0. 退出");
    }
    public void showStudentMenu(String studentId) {
        out.println();
        out.println("===== 学生菜单（" + studentId + "）=====");
        out.println("1. 浏览课程");
        out.println("2. 选课");
        out.println("3. 退课");
        out.println("4. 我的课表");
        out.println("0. 退出并保存");
    }
    // ---------------- 提示信息 ----------------
    public void showMessage(String message) {
        out.println(message);
    }
    public void showLoginFailure(String rawId) {
        out.println("学号不存在：" + rawId + "（有效学号 " + com.echo.course.model.Student.MIN_ID_NUMBER
                + " - " + com.echo.course.model.Student.MAX_ID_NUMBER + "），请重试，或输入 0 返回");
    }
    public void showSaved() {
        out.println();
        out.println("数据已保存到 courses.txt / students.txt，再见");
    }
    public void showError(String message) {
        out.println("[错误] " + message);
    }
    // ---------------- 课程列表 ----------------
    public void showCourses(List<Course> courses) {
        out.println();
        if (courses.isEmpty()) {
            out.println("本学期暂无可选课程");
            return;
        }
        out.println("===== 课程列表（共 " + courses.size() + " 门，学分降序，同分按编号升序）=====");
        TextTable table = new TextTable("编号", "课程名称", "学分", "上课时间", "容量", "已选");
        for (Course course : courses) {
            table.addRow(course.getCode(), course.getName(), credits(course.getCredits()),
                    course.getTime().format(), course.getCapacity(), course.getEnrolledCount());
        }
        out.print(table.render());
    }
    // ---------------- 选课 / 退课结果 ----------------
    public void showEnrollResult(EnrollmentResult result) {
        out.println();
        Course course = result.getCourse();
        switch (result.getStatus()) {
            case ENROLLED:
                out.println("选课成功：" + describe(course) + "，当前 "
                        + course.getEnrolledCount() + "/" + course.getCapacity());
                break;
            case CAPACITY_FULL:
                out.println("选课失败：课程已满（" + course.getEnrolledCount() + "/" + course.getCapacity()
                        + "），无法选课：" + codeAndName(course));
                break;
            case ALREADY_ENROLLED:
                out.println("选课失败：你已选过该课程：" + codeAndName(course));
                break;
            case TIME_CONFLICT:
                out.println("选课失败：时间冲突" + describe(course)
                        + "与已选课程 " + describe(result.getConflict())
                        + "在" + overlapText(course.getTime(), result.getConflict().getTime()) + "重叠");
                break;
            case COURSE_NOT_FOUND:
                out.println("选课失败：课程编号不存在：" + result.getRequestedCode());
                break;
            default:
                out.println("选课失败：" + result.getStatus());
        }
    }
    public void showDropResult(EnrollmentResult result) {
        out.println();
        Course course = result.getCourse();
        switch (result.getStatus()) {
            case DROPPED:
                out.println("退课成功：" + describe(course) + "，当前 "
                        + course.getEnrolledCount() + "/" + course.getCapacity());
                break;
            case NOT_ENROLLED:
                out.println("退课失败：你未选该课程：" + codeAndName(course));
                break;
            case COURSE_NOT_FOUND:
                out.println("退课失败：课程编号不存在：" + result.getRequestedCode());
                break;
            default:
                out.println("退课失败：" + result.getStatus());
        }
    }
    // ---------------- 课表 ----------------
    public void showTimetable(Timetable timetable, String studentId) {
        out.println();
        if (timetable.isEmpty()) {
            out.println("本学期暂无课程");
            return;
        }
        out.println("===== 我的课表（" + studentId + "）=====");
        for (Weekday day : Weekday.values()) {
            out.println(day.getLabel());
            List<Course> dayCourses = timetable.getCourses(day);
            if (dayCourses.isEmpty()) {
                out.println("  （无课程）");
                continue;
            }
            TextTable table = new TextTable(false, "课程名称", "上课时间", "学分");
            for (Course course : dayCourses) {
                table.addRow(course.getName(), course.getTime().format(), credits(course.getCredits()));
            }
            out.print(indent(table.render()));
        }
        out.println("----------------------------------------");
        out.println("合计：" + timetable.getCourseCount() + " 门，" + credits(timetable.getTotalCredits()) + " 学分");
    }
    // ---------------- 小工具 ----------------
    private static String describe(Course course) {
        return codeAndName(course) + "（" + course.getTime().format() + "，" + credits(course.getCredits()) + " 学分）";
    }
    private static String codeAndName(Course course) {
        return course.getCode() + " " + course.getName();
    }
    private static String credits(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
    /*给整块文本加两格缩进，用于课表里每天的小组*/
    private static String indent(String block) {
        StringBuilder sb = new StringBuilder();
        for (String line : block.split("\n", -1)) {
            if (!line.isEmpty()) {
                sb.append("  ").append(line).append('\n');
            }
        }
        return sb.toString();
    }
    /*把两个时间段的交集说成人话：第 4 节 / 第 4-5 节*/
    private static String overlapText(TimeSlot a, TimeSlot b) {
        int from = Math.max(a.getStartPeriod(), b.getStartPeriod());
        int to = Math.min(a.getEndPeriod(), b.getEndPeriod());
        return from == to ? "第 " + from + " 节" : "第 " + from + "-" + to + " 节";
    }
}