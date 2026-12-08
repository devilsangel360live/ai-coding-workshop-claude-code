package com.example.taskmanager.domain.tasks;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Priority enum.
 * Tests the values, their ordering levels, and parsing with fromString.
 */
@DisplayName("Priority")
class PriorityTest {

    @Nested
    @DisplayName("Values and Levels")
    class ValuesAndLevels {

        @Test
        @DisplayName("should define exactly four priorities in ascending order")
        void shouldDefineExactlyFourPrioritiesInAscendingOrder() {
            // Act
            Priority[] values = Priority.values();

            // Assert
            assertArrayEquals(
                    new Priority[] {Priority.LOW, Priority.MEDIUM, Priority.HIGH, Priority.CRITICAL},
                    values);
        }

        @ParameterizedTest(name = "{0} has level {1}")
        @CsvSource({"LOW, 1", "MEDIUM, 2", "HIGH, 3", "CRITICAL, 4"})
        @DisplayName("should expose numeric level for ordering")
        void shouldExposeNumericLevelForOrdering(Priority priority, int expectedLevel) {
            // Act
            int level = priority.getLevel();

            // Assert
            assertEquals(expectedLevel, level);
        }
    }

    @Nested
    @DisplayName("Parsing with fromString")
    class FromString {

        @Test
        @DisplayName("should return high when value is lowercase high")
        void shouldReturnHighWhenValueIsLowercaseHigh() {
            // Act
            Priority priority = Priority.fromString("high");

            // Assert
            assertEquals(Priority.HIGH, priority);
        }

        @ParameterizedTest(name = "\"{0}\" parses to {1}")
        @CsvSource({"low, LOW", "Medium, MEDIUM", "HIGH, HIGH", "cRiTiCaL, CRITICAL"})
        @DisplayName("should parse value regardless of case")
        void shouldParseValueRegardlessOfCase(String value, Priority expected) {
            // Act
            Priority priority = Priority.fromString(value);

            // Assert
            assertEquals(expected, priority);
        }

        @ParameterizedTest(name = "rejects \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "urgent", "highest", "1"})
        @DisplayName("should throw illegal argument exception listing valid values when value is invalid")
        void shouldThrowIllegalArgumentExceptionListingValidValuesWhenValueIsInvalid(String value) {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class, () -> Priority.fromString(value));

            String message = exception.getMessage();
            assertTrue(message.contains("LOW"), message);
            assertTrue(message.contains("MEDIUM"), message);
            assertTrue(message.contains("HIGH"), message);
            assertTrue(message.contains("CRITICAL"), message);
        }
    }
}
