package com.example.taskmanager.application.ports;

import com.example.taskmanager.domain.tasks.Task;

/**
 * Outbound port for push notification delivery. Infrastructure provides the adapter.
 */
public interface PushSender {

    /**
     * Sends a push notification for the task.
     *
     * @param task the task to notify about
     */
    void send(Task task);
}
