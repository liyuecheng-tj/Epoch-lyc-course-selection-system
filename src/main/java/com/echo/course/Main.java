package com.echo.course;
import com.echo.course.repository.CourseRepository;
import com.echo.course.repository.DataAccessException;
import com.echo.course.repository.StudentRepository;
import com.echo.course.service.EnrollmentService;
import com.echo.course.ui.ConsoleApp;
import com.echo.course.ui.ConsoleView;
import com.echo.course.ui.InputReader;
import java.nio.file.Path;

public final class Main {
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        try {
            EnrollmentService service = EnrollmentService.open(
                    Path.of(CourseRepository.FILE_NAME),
                    Path.of(StudentRepository.FILE_NAME));
            new ConsoleApp(service, new InputReader(System.in), view).run();
            service.saveAll();
            view.showSaved();
        } catch (DataAccessException e) {
            view.showError("保存失败：" + e.getMessage());
            System.exit(1);
        } catch (RuntimeException e) {
            view.showError("程序异常终止：" + e.getClass().getSimpleName() + "：" + e.getMessage());
            System.exit(2);
        }
    }
}