package com.echo.course.repository;

import com.echo.course.model.Course;
import com.echo.course.model.Student;
import com.echo.course.model.TimeSlot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//给定初始数据源：20 门课程（学分、容量、时间合法，人数全 0）和 50 个学号为 2024001—2024050、没有选课的学生。

public final class PresetData {
    /*课程模板：类加载时构建一次，之后只读*/
    private static final List<Course> COURSE_TEMPLATES = buildCourses();
    private PresetData() {
        // 工具类，不允许实例化
    }

    public static List<Course> courses() {
        List<Course> copy = new ArrayList<>(COURSE_TEMPLATES.size());
        for (Course template : COURSE_TEMPLATES) {
            // 用 of(...) 重建：人数自动归零；TimeSlot 不可变，直接复用同一个实例
            copy.add(Course.of(template.getCode(), template.getName(), template.getCredits(),
                    template.getTime(), template.getCapacity()));
        }
        return copy;
    }

    public static List<Student> students() {
        List<Student> list = new ArrayList<>();
        for (int number = Student.MIN_ID_NUMBER; number <= Student.MAX_ID_NUMBER; number++) {
            list.add(Student.of(String.valueOf(number)));
        }
        return list;
    }
    private static List<Course> buildCourses() {
        List<Course> list = new ArrayList<>();
        add(list, "C01", "高等数学", 4.0, "周一第1-2节", 60);
        add(list, "C02", "线性代数", 3.0, "周一第3-4节", 55);
        add(list, "C03", "大学物理", 3.5, "周二第1-2节", 50);
        add(list, "C04", "程序设计基础", 4.0, "周二第3-4节", 60);
        add(list, "C05", "数据结构", 4.0, "周三第1-2节", 50);
        add(list, "C06", "计算机组成原理", 3.5, "周三第3-4节", 45);
        add(list, "C07", "操作系统", 4.0, "周四第1-2节", 45);
        add(list, "C08", "计算机网络", 3.5, "周四第3-4节", 45);
        add(list, "C09", "数据库系统", 3.0, "周五第1-2节", 40);
        add(list, "C10", "软件工程", 3.0, "周五第3-4节", 40);
        add(list, "C11", "算法设计与分析", 3.0, "周一第4-5节", 35);
        add(list, "C12", "编译原理", 3.5, "周二第5-6节", 35);
        add(list, "C13", "人工智能导论", 2.5, "周三第5-6节", 40);
        add(list, "C14", "机器学习", 3.0, "周四第5-6节", 35);
        add(list, "C15", "数字逻辑", 2.5, "周五第5-6节", 40);
        add(list, "C16", "概率论与数理统计", 3.0, "周一第7-8节", 50);
        add(list, "C17", "离散数学", 2.5, "周二第7-8节", 45);
        add(list, "C18", "信息安全导论", 2.0, "周三第7-8节", 30);
        add(list, "C19", "嵌入式系统", 2.5, "周四第7-8节", 30);
        add(list, "C20", "科技写作", 1.0, "周五第7-8节", 30);
        return Collections.unmodifiableList(list);
    }
    private static void add(List<Course> list, String code, String name,
                            double credits, String time, int capacity) {
        // 直接走 Course.of：学分、容量、时间格式的校验规则与运行时完全一致，
        // 数据写错会在类加载时立刻炸出来，不会潜伏到运行时
        list.add(Course.of(code, name, credits, TimeSlot.parse(time), capacity));
    }
}