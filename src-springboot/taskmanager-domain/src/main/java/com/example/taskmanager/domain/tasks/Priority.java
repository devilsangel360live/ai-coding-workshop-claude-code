package com.example.taskmanager.domain.tasks;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Task priority, ordered by level from LOW (1) to CRITICAL (4).
 */
public enum Priority {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    private static final String VALID_VALUES = Arrays.stream(values())
            .map(Priority::name)
            .collect(Collectors.joining(", "));

    private final int level;

    Priority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    /**
     * Parses a priority name, ignoring case.
     *
     * @param value the priority name, e.g. "high"
     * @return the matching priority
     * @throws IllegalArgumentException if the value is null, blank, or not a priority name
     */
    public static Priority fromString(String value) {
        if (value == null || value.isBlank()) {
            throw invalid(value);
        }
        String normalized = value.toUpperCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(priority -> priority.name().equals(normalized))
                .findFirst()
                .orElseThrow(() -> invalid(value));
    }

    private static IllegalArgumentException invalid(String value) {
        return new IllegalArgumentException(
                "Invalid priority '" + value + "'. Valid values are: " + VALID_VALUES);
    }
}
