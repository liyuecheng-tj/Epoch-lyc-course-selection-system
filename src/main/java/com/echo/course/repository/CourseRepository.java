package com.echo.course.repository;

import com.echo.course.model.Course;
import com.echo.course.model.TimeSlot;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
//专门负责course.txt，把 6 列文本逐行解析成 Course，坏行跳过并报告行号，整体不可用时回退预置

public final class CourseRepository {

    public static final String FILE_NAME = "courses.txt";

    private static final int FIELD_COUNT = 6;
    private final Path file;
    public CourseRepository(Path file) {
        this.file = Objects.requireNonNull(file, "文件路径不能为空");
    }
    public Path getFile() {
        return file;
    }
    public LoadResult<Course> load() {
        List<String> warnings = new ArrayList<>();

        if (!Files.exists(file)) {
            List<Course> preset = PresetData.courses();
            warnings.add("未找到 " + file + "，已使用内置的 " + preset.size() + " 门预置课程");
            return LoadResult.fromPreset(preset, warnings);
        }

        List<String> lines;
        try {
            lines = TextFiles.readAllLines(file);
        } catch (MalformedInputException e) {
            warnings.add(file + " 不是 UTF-8 编码，已改用内置预置课程");
            return LoadResult.fromPreset(PresetData.courses(), warnings);
        } catch (IOException e) {
            warnings.add("读取 " + file + " 失败（" + e.getMessage() + "），已改用内置预置课程");
            return LoadResult.fromPreset(PresetData.courses(), warnings);
        }

        List<Course> courses = new ArrayList<>();
        Map<String, Integer> firstLineOfCode = new HashMap<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNo = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;   // 空行不算错误，直接跳过
            }

            Course course = parseRow(line, lineNo, warnings);
            if (course == null) {
                continue;
            }
            if (firstLineOfCode.containsKey(course.getCode())) {
                warnings.add("第 " + lineNo + " 行：课程编号 " + course.getCode()
                        + " 与第 " + firstLineOfCode.get(course.getCode()) + " 行重复，已忽略本行");
                continue;
            }
            firstLineOfCode.put(course.getCode(), lineNo);
            courses.add(course);
        }

        if (courses.isEmpty()) {
            warnings.add(file + " 中没有一行有效的课程数据，已改用内置预置课程");
            return LoadResult.fromPreset(PresetData.courses(), warnings);
        }
        return LoadResult.fromFile(courses, warnings);
    }

    public void save(Collection<Course> courses) {
        Objects.requireNonNull(courses, "课程列表不能为空");
        List<String> lines = new ArrayList<>(courses.size());
        for (Course course : courses) {
            lines.add(String.join(",",
                    course.getCode(),
                    course.getName(),
                    String.format(Locale.ROOT, "%.1f", course.getCredits()),
                    course.getTime().format(),
                    String.valueOf(course.getCapacity()),
                    String.valueOf(course.getEnrolledCount())));
        }
        try {
            TextFiles.writeAtomically(file, lines);
        } catch (IOException e) {
            throw new DataAccessException("保存 " + file + " 失败：" + e.getMessage(), e);
        }
    }

    private Course parseRow(String line, int lineNo, List<String> warnings) {
        String[] parts = line.split(",", -1);
        if (parts.length != FIELD_COUNT) {
            warnings.add("第 " + lineNo + " 行：应有 " + FIELD_COUNT + " 个字段，实际 "
                    + parts.length + " 个，已跳过");
            return null;
        }

        String code = parts[0].trim();
        String name = parts[1].trim();
        String creditsText = parts[2].trim();
        String timeText = parts[3].trim();
        String capacityText = parts[4].trim();
        String enrolledText = parts[5].trim();

        try {
            double credits = Double.parseDouble(creditsText);
            int capacity = Integer.parseInt(capacityText);
            TimeSlot time = TimeSlot.parse(timeText);
            int enrolled = parseEnrolled(enrolledText, capacity, lineNo, warnings);
            return Course.restore(code, name, credits, time, capacity, enrolled);
        } catch (NumberFormatException e) {
            warnings.add("第 " + lineNo + " 行：学分或容量不是数字（" + creditsText + " / " + capacityText + "），已跳过");
            return null;
        } catch (IllegalArgumentException e) {
            warnings.add("第 " + lineNo + " 行：" + e.getMessage() + "，已跳过");
            return null;
        }
    }

    private int parseEnrolled(String text, int capacity, int lineNo, List<String> warnings) {
        try {
            int enrolled = Integer.parseInt(text);
            if (enrolled < 0 || enrolled > capacity) {
                warnings.add("第 " + lineNo + " 行：已选人数 " + enrolled + " 超出 0-" + capacity
                        + "，按 0 处理（启动时会按学生列表重算）");
                return 0;
            }
            return enrolled;
        } catch (NumberFormatException e) {
            warnings.add("第 " + lineNo + " 行：已选人数不是整数（" + text
                    + "），按 0 处理（启动时会按学生列表重算）");
            return 0;
        }
    }
}