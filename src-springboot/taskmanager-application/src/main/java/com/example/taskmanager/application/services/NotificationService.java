package com.example.taskmanager.application.services;

import com.example.taskmanager.domain.tasks.Task;

/**
 * Sends notifications about a task through email, SMS, both, or push.
 */
public interface NotificationService {

    /**
     * Sends an email notification about the task.
     *
     * @param task the task to notify about
     * @throws IllegalArgumentException if task is null
     */
    void sendEmail(Task task);

    /**
     * Sends an SMS notification about the task.
     *
     * @param task the task to notify about
     * @throws IllegalArgumentException if task is null
     */
    void sendSms(Task task);

    /**
     * Sends a push notification about the task.
     *
     * @param task the task to notify about
     * @throws IllegalArgumentException if task is null
     */
    void sendPush(Task task);

    /**
     * Sends both email and SMS notifications about the task. Fails if either channel fails.
     *
     * @param task the task to notify about
     * @throws IllegalArgumentException if task is null
     */
    void sendBoth(Task task);
}
