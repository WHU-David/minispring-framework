package edu.course.minispring.tests.support;

import edu.course.minispring.aop.trace.TraceSink;

import java.util.ArrayList;
import java.util.List;

/**
 * 轨迹接收器的替身：记录拦截器写下的轨迹行，测试据此断言固定顺序，
 * 不必读控制台输出。
 */
public class RecordingTraceSink implements TraceSink {

    private final List<String> lines = new ArrayList<>();

    @Override
    public void log(String message) {
        lines.add(message);
    }

    public List<String> lines() {
        return List.copyOf(lines);
    }

    public void clear() {
        lines.clear();
    }
}
