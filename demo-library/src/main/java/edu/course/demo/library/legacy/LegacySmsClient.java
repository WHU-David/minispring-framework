package edu.course.demo.library.legacy;

/**
 * Immutable third-party simulation. Do not modify its class declaration or
 * public method signature.
 */
public final class LegacySmsClient {

    public boolean pushText(String phone, String text) {
        // Simulated gateway; no network access.
        return true;
    }
}
