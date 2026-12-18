package com.echo.course.ui;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
//用BufferedReader.readLine() 统一读取整行输入、去空白、处理空输入
//并用非受检的EndOfInputException在输入结束时一次跳出所有菜单层级，最后由 Main 正常保存退出。
//把“提示 → 读一行 → 去空白 → 空输入重试 → 输入结束”封装起来，避免各处重复

public final class InputReader {
    private final BufferedReader reader;
    private final PrintStream out;
    public InputReader(InputStream in) {
        this(in, System.out);
    }
    public InputReader(InputStream in, PrintStream out) {
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
    }
    public String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        String line;
        try {
            line = reader.readLine();
        } catch (IOException e) {
            throw new EndOfInputException();
        }
        if (line == null) {
            throw new EndOfInputException();
        }
        return line.trim();
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            out.println("输入不能为空，请重新输入。");
        }
    }
}
