package com.example.taskmanager.application.services;

import com.example.taskmanager.application.ports.EmailSender;
import com.example.taskmanager.application.ports.PushSender;
import com.example.taskmanager.application.ports.SmsSender;
import com.example.taskmanager.domain.tasks.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DefaultNotificationService.
 * Verifies delegation to the EmailSender, SmsSender and PushSender ports using Mockito.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultNotificationService Unit Tests")
class DefaultNotificationServiceTest {

    @Mock
    private EmailSender emailSender;

    @Mock
    private SmsSender smsSender;

    @Mock
    private PushSender pushSender;

    @InjectMocks
    private DefaultNotificationService notificationService;

    @Nested
    @DisplayName("Send Email Operations")
    class SendEmailOperations {

        @Test
        @DisplayName("should send email when task is valid")
        void shouldSendEmailWhenTaskIsValid() {
            // Arrange
            Task task = Task.create("Review pull request");

            // Act
            notificationService.sendEmail(task);

            // Assert
            verify(emailSender, times(1)).send(task);
            verify(smsSender, never()).send(any(Task.class));
        }

        @Test
        @DisplayName("should throw illegal argument exception when task is null")
        void shouldThrowIllegalArgumentExceptionWhenTaskIsNull() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> notificationService.sendEmail(null));

            verify(emailSender, never()).send(any(Task.class));
        }
    }

    @Nested
    @DisplayName("Send SMS Operations")
    class SendSmsOperations {

        @Test
        @DisplayName("should send sms when task is valid")
        void shouldSendSmsWhenTaskIsValid() {
            // Arrange
            Task task = Task.create("Review pull request");

            // Act
            notificationService.sendSms(task);

            // Assert
            verify(smsSender, times(1)).send(task);
            verify(emailSender, never()).send(any(Task.class));
        }

        @Test
        @DisplayName("should throw illegal argument exception when task is null")
        void shouldThrowIllegalArgumentExceptionWhenTaskIsNull() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> notificationService.sendSms(null));

            verify(smsSender, never()).send(any(Task.class));
        }
    }

    @Nested
    @DisplayName("Send Both Operations")
    class SendBothOperations {

        @Test
        @DisplayName("should send email and sms when task is valid")
        void shouldSendEmailAndSmsWhenTaskIsValid() {
            // Arrange
            Task task = Task.create("Review pull request");

            // Act
            notificationService.sendBoth(task);

            // Assert
            verify(emailSender, times(1)).send(task);
            verify(smsSender, times(1)).send(task);
        }

        @Test
        @DisplayName("should throw and skip sms when email fails")
        void shouldThrowAndSkipSmsWhenEmailFails() {
            // Arrange
            Task task = Task.create("Review pull request");
            IllegalStateException failure = new IllegalStateException("Email delivery failed");
            doThrow(failure).when(emailSender).send(task);

            // Act & Assert
            IllegalStateException thrown = assertThrows(
                    IllegalStateException.class, () -> notificationService.sendBoth(task));

            assertSame(failure, thrown);
            verify(smsSender, never()).send(any(Task.class));
        }

        @Test
        @DisplayName("should throw when sms fails")
        void shouldThrowWhenSmsFails() {
            // Arrange
            Task task = Task.create("Review pull request");
            IllegalStateException failure = new IllegalStateException("SMS delivery failed");
            doThrow(failure).when(smsSender).send(task);

            // Act & Assert
            IllegalStateException thrown = assertThrows(
                    IllegalStateException.class, () -> notificationService.sendBoth(task));

            assertSame(failure, thrown);
            verify(emailSender, times(1)).send(task);
        }

        @Test
        @DisplayName("should throw illegal argument exception when task is null")
        void shouldThrowIllegalArgumentExceptionWhenTaskIsNull() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> notificationService.sendBoth(null));

            verify(emailSender, never()).send(any(Task.class));
            verify(smsSender, never()).send(any(Task.class));
        }
    }

    @Nested
    @DisplayName("Send Push Operations")
    class SendPushOperations {

        @Test
        @DisplayName("should send push when task is valid")
        void shouldSendPushWhenTaskIsValid() {
            // Arrange
            Task task = Task.create("Review pull request");

            // Act
            notificationService.sendPush(task);

            // Assert
            verify(pushSender, times(1)).send(task);
            verify(emailSender, never()).send(any(Task.class));
            verify(smsSender, never()).send(any(Task.class));
        }

        @Test
        @DisplayName("should throw illegal argument exception when task is null")
        void shouldThrowIllegalArgumentExceptionWhenTaskIsNull() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> notificationService.sendPush(null));

            verify(pushSender, never()).send(any(Task.class));
        }
    }
}
