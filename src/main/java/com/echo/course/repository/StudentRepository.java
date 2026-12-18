package com.echo.course.repository;

import com.echo.course.model.Student;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
//专门负责student.txt，把“学号+课程编号列表”解析成 Student，
//非法学号跳过、重复学号保留第一条、缺少的合法学号补成无选课，保存时按学号升序输出

public final class StudentRepository {
    public static final String FILE_NAME = "students.txt";
    private final Path file;
    public StudentRepository(Path file) {
        this.file = Objects.requireNonNull(file, "文件路径不能为空");
    }
    public Path getFile() {
        return file;
    }
    public LoadResult<Student> load() {
        List<String> warnings = new ArrayList<>();
        if (!Files.exists(file)) {
            List<Student> preset = PresetData.students();
            warnings.add("未找到 " + file + "，已使用内置的 " + preset.size() + " 名预置学生（均无选课）");
            return LoadResult.fromPreset(preset, warnings);
        }
        List<String> lines;
        try {
            lines = TextFiles.readAllLines(file);
        } catch (MalformedInputException e) {
            warnings.add(file + " 不是 UTF-8 编码，已改用内置预置学生");
            return LoadResult.fromPreset(PresetData.students(), warnings);
        } catch (IOException e) {
            warnings.add("读取 " + file + " 失败（" + e.getMessage() + "），已改用内置预置学生");
            return LoadResult.fromPreset(PresetData.students(), warnings);
        }
        Map<String, Student> byId = new LinkedHashMap<>();
        Map<String, Integer> firstLineOfId = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            int lineNo = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            List<String> codes = new ArrayList<>(parts.length - 1);
            for (int k = 1; k < parts.length; k++) {
                codes.add(parts[k]);
            }
            Student student;
            try {
                // 学号非法会在这里抛出来；课程编号的规范化与去重由 Student 负责
                student = Student.restore(parts[0], codes);
            } catch (IllegalArgumentException e) {
                warnings.add("第 " + lineNo + " 行：" + e.getMessage() + "，已跳过");
                continue;
            }
            if (byId.containsKey(student.getId())) {
                warnings.add("第 " + lineNo + " 行：学号 " + student.getId()
                        + " 与第 " + firstLineOfId.get(student.getId()) + " 行重复，已忽略本行");
                continue;
            }
            firstLineOfId.put(student.getId(), lineNo);
            byId.put(student.getId(), student);
        }
        if (byId.isEmpty()) {
            warnings.add(file + " 中没有一行有效的学生数据，已使用内置的 "
                    + PresetData.students().size() + " 名预置学生");
            return LoadResult.fromPreset(PresetData.students(), warnings);
        }
        int missing = fillMissingRoster(byId);
        if (missing > 0) {
            warnings.add(file + " 中缺少 " + missing + " 个学号，已按“无选课”补齐");
        }
        List<Student> students = new ArrayList<>(byId.values());
        students.sort(Comparator.comparing(Student::getId));
        return LoadResult.fromFile(students, warnings);
    }
    public void save(Collection<Student> students) {
        Objects.requireNonNull(students, "学生列表不能为空");
        List<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparing(Student::getId));
        List<String> lines = new ArrayList<>(sorted.size());
        for (Student student : sorted) {
            StringBuilder line = new StringBuilder(student.getId());
            for (String code : student.getCourseCodes()) {
                line.append(',').append(code);
            }
            lines.add(line.toString());
        }
        try {
            TextFiles.writeAtomically(file, lines);
        } catch (IOException e) {
            throw new DataAccessException("保存 " + file + " 失败：" + e.getMessage(), e);
        }
    }
    private int fillMissingRoster(Map<String, Student> byId) {
        int missing = 0;
        for (int number = Student.MIN_ID_NUMBER; number <= Student.MAX_ID_NUMBER; number++) {
            String id = String.valueOf(number);
            if (!byId.containsKey(id)) {
                byId.put(id, Student.of(id));
                missing++;
            }
        }
        return missing;
    }
}
