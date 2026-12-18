package com.echo.course.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/*把“加载到的数据 + 加载过程中的警告 + 数据来源”作为一个不可变的整体交给上层ui，
 *关键方法：LoadResult，用来构造警告*/

public final class LoadResult<T> {

    public enum Source {
        FILE,
        PRESET
    }

    private final List<T> items;
    private final List<String> warnings;
    private final Source source;

    private LoadResult(List<T> items, List<String> warnings, Source source) {
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.warnings = Collections.unmodifiableList(new ArrayList<>(warnings));
        this.source = source;
    }

    public static <T> LoadResult<T> fromFile(List<T> items, List<String> warnings) {
        return new LoadResult<>(items, warnings, Source.FILE);
    }

    public static <T> LoadResult<T> fromPreset(List<T> items, List<String> warnings) {
        return new LoadResult<>(items, warnings, Source.PRESET);
    }

    /*读到的数据（只读视图）*/
    public List<T> getItems() {
        return items;
    }

    /*加载过程中发现的问题，按发生顺序排列；没有问题就是空列表*/
    public List<String> getWarnings() {
        return warnings;
    }

}
