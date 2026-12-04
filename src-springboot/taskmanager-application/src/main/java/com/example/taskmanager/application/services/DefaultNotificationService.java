package com.example.taskmanager.application.services;

import com.example.taskmanager.application.ports.EmailSender;
import com.example.taskmanager.application.ports.SmsSender;
import com.example.taskmanager.domain.tasks.Task;

/**
 * Sends task notifications through the EmailSender and SmsSender ports.
 *
 * Plain class (not a Spring bean) until infrastructure adapters for both ports exist.
 */
public class DefaultNotificationService implements NotificationService {

    private final EmailSender emailSender;
    private final SmsSender smsSender;

    public DefaultNotificationService(EmailSender emailSender, SmsSender smsSender) {
        this.emailSender = emailSender;
        this.smsSender = smsSender;
    }

    @Override
    public void sendEmail(Task task) {
        requireTask(task);
        emailSender.send(task);
    }

    @Override
    public void sendSms(Task task) {
        requireTask(task);
        smsSender.send(task);
    }

    /**
     * Sends email first, then SMS. Stops at the first failure and propagates it unchanged.
     */
    @Override
    public void sendBoth(Task task) {
        sendEmail(task);
        sendSms(task);
    }

    private static void requireTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task must not be null");
        }
    }
}
