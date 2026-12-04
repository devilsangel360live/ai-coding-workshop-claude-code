package com.example.taskmanager.application.ports;

import com.example.taskmanager.domain.tasks.Task;

/**
 * Outbound port for SMS delivery. Infrastructure provides the adapter.
 */
public interface SmsSender {

    /**
     * Sends an SMS notification for the task.
     *
     * @param task the task to notify about
     */
    void send(Task task);
}
