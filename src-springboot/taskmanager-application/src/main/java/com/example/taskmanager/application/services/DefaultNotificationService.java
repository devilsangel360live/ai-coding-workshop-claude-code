package com.example.taskmanager.application.services;

import com.example.taskmanager.application.ports.EmailSender;
import com.example.taskmanager.application.ports.PushSender;
import com.example.taskmanager.application.ports.SmsSender;
import com.example.taskmanager.domain.tasks.Task;

/**
 * Sends task notifications through the EmailSender, SmsSender and PushSender ports.
 *
 * Plain class (not a Spring bean) until infrastructure adapters for all ports exist.
 */
public class DefaultNotificationService implements NotificationService {

    private final EmailSender emailSender;
    private final SmsSender smsSender;
    private final PushSender pushSender;

    public DefaultNotificationService(EmailSender emailSender, SmsSender smsSender, PushSender pushSender) {
        this.emailSender = emailSender;
        this.smsSender = smsSender;
        this.pushSender = pushSender;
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

    @Override
    public void sendPush(Task task) {
        requireTask(task);
        pushSender.send(task);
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
