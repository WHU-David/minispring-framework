package edu.course.minispring.tests.support;

import edu.course.minispring.aop.trace.TraceSink;

import java.util.ArrayList;
import java.util.List;

/**
 * TraceSink test double: records interceptor trace lines so tests can assert the fixed
 * order instead of reading the console.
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
