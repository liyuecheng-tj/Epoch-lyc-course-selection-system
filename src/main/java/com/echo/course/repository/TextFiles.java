package com.echo.course.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
//负责两个 Repository 完全相同的底层IO细节：UTF-8 编解码、临时文件与原子替换


final class TextFiles {
    private TextFiles() {
    }
    static List<String> readAllLines(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (!lines.isEmpty()) {
            String first = lines.get(0);
            if (!first.isEmpty() && first.charAt(0) == '\uFEFF') {
                List<String> fixed = new ArrayList<>(lines);
                fixed.set(0, first.substring(1));
                return fixed;
            }
        }
        return lines;
    }

    static void writeAtomically(Path file, List<String> lines) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, file,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            // 部分网络盘不支持原子移动，退化为普通替换
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}