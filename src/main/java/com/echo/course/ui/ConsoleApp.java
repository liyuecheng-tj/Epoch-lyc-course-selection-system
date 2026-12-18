package com.echo.course.ui;
import com.echo.course.model.Student;
import com.echo.course.service.EnrollmentService;
import java.util.Optional;

//把用户选择转成 service 调用，再把结果显示交给 View
//用嵌套的 while 循环和exitRequested标志实现三级流程（主菜单、登录、学生菜单）的菜单状态机

public final class ConsoleApp {
    private final EnrollmentService service;
    private final InputReader input;
    private final ConsoleView view;

    private boolean exitRequested;
    public ConsoleApp(EnrollmentService service, InputReader input, ConsoleView view) {
        this.service = service;
        this.input = input;
        this.view = view;
    }
    public void run() {
        view.showStartup(service.getCourseCount(), service.getStudentCount(), service.getLoadWarnings());
        try {
            while (!exitRequested) {
                view.showMainMenu();
                String choice = input.readNonEmpty("请选择：");
                switch (choice) {
                    case "1":
                        login();
                        break;
                    case "0":
                        exitRequested = true;
                        break;
                    default:
                        view.showMessage("无效选项：请输入 1 或 0。");
                        break;
                }
            }
        } catch (EndOfInputException e) {
            // 输入结束当作正常退出：先提示，再由 main 保存
            view.showMessage("");
            view.showMessage("输入已结束，正在保存并退出。");
        }
    }
    private void login() {
        while (!exitRequested) {
            String rawId = input.readNonEmpty("请输入学号（输入 0 返回）：");
            if ("0".equals(rawId)) {
                return;
            }
            Optional<Student> student = service.login(rawId);
            if (student.isPresent()) {
                studentSession(student.get());
                return;
            }
            view.showLoginFailure(rawId);
        }
    }
    private void studentSession(Student student) {
        while (!exitRequested) {
            view.showStudentMenu(student.getId());
            String choice = input.readNonEmpty("请选择：");
            switch (choice) {
                case "1":
                    view.showCourses(service.listCourses());
                    break;
                case "2":
                    enroll(student);
                    break;
                case "3":
                    drop(student);
                    break;
                case "4":
                    view.showTimetable(service.timetable(student), student.getId());
                    break;
                case "0":
                    exitRequested = true;
                    break;
                default:
                    view.showMessage("无效选项：请输入 0-4。");
                    break;
            }
        }
    }
    private void enroll(Student student) {
        String code = input.readNonEmpty("请输入课程编号（输入 0 返回）：");
        if ("0".equals(code)) {
            return;
        }
        view.showEnrollResult(service.enroll(student, code));
    }
    private void drop(Student student) {
        String code = input.readNonEmpty("请输入课程编号（输入 0 返回）：");
        if ("0".equals(code)) {
            return;
        }
        view.showDropResult(service.drop(student, code));
    }
}