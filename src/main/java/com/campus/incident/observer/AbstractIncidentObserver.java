package com.campus.incident.observer;

import com.campus.incident.model.IncidentStatusChangedEvent;
import com.campus.incident.strategy.NotificationContext;

import java.util.Objects;

/**
 * Shared observer behavior: format a role-specific message, then deliver it
 * through the currently selected notification strategy.
 *
 * OBSERVER PATTERN: concrete observers implement update(...) indirectly through
 * this template method.
 * STRATEGY PATTERN: observers depend on NotificationContext (the context), not on
 * any concrete Email/SMS/In-App strategy. Swapping the strategy requires no changes here.
 */
public abstract class AbstractIncidentObserver implements Observer {
    private final String name;
    private final String role;
    private final String recipient;
    private final NotificationContext notifier;

    protected AbstractIncidentObserver(String name,
                                       String role,
                                       String recipient,
                                       NotificationContext notifier) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Observer name is required.");
        }
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Observer role is required.");
        }
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("Observer recipient is required.");
        }
        this.name = name.trim();
        this.role = role.trim();
        this.recipient = recipient.trim();
        this.notifier = Objects.requireNonNull(notifier, "NotificationContext is required.");
    }

    @Override
    public final void update(IncidentStatusChangedEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Status-change event is required.");
        }
        // The observer delivers through the injected context, so the active
        // strategy is resolved at runtime (Email, SMS, or In-App).
        notifier.send(recipient, formatMessage(event));
    }

    /**
     * Each observer supplies its own role-specific wording.
     */
    protected abstract String formatMessage(IncidentStatusChangedEvent event);

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final String getRole() {
        return role;
    }

    @Override
    public final String getRecipient() {
        return recipient;
    }
}
