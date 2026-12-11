package com.campus.incident.strategy;

/**
 * STRATEGY PATTERN: common interface for all notification channels.
 * Incident management and observer classes never depend on a concrete channel.
 */
public interface NotificationStrategy {
    /**
     * Simulates sending a notification through this channel.
     */
    void send(String recipient, String message);

    /**
     * Human-readable channel name, used by menus and status messages.
     */
    String getName();
}
