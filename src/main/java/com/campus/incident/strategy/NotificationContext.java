package com.campus.incident.strategy;

import java.util.Objects;

/**
 * STRATEGY PATTERN: Context / Notifier.
 * Holds the active NotificationStrategy and delegates send(...) to it.
 * Swapping the strategy at runtime changes the delivery channel without
 * modifying Incident, observers, or the service.
 */
public final class NotificationContext {
    private NotificationStrategy strategy;

    public NotificationContext(NotificationStrategy initialStrategy) {
        setStrategy(initialStrategy);
    }

    public void setStrategy(NotificationStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "Notification strategy is required.");
    }

    public NotificationStrategy getStrategy() {
        return strategy;
    }

    public String getStrategyName() {
        return strategy.getName();
    }

    public void send(String recipient, String message) {
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("Notification recipient is required.");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Notification message is required.");
        }
        strategy.send(recipient.trim(), message);
    }
}
