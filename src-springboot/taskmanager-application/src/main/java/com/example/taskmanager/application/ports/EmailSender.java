package com.example.taskmanager.application.ports;

import com.example.taskmanager.domain.tasks.Task;

/**
 * Outbound port for email delivery. Infrastructure provides the adapter.
 */
public interface EmailSender {

    /**
     * Sends an email notification for the task.
     *
     * @param task the task to notify about
     */
    void send(Task task);
}
