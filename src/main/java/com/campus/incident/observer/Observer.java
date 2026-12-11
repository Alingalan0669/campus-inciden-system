package com.campus.incident.observer;

import com.campus.incident.model.IncidentStatusChangedEvent;

/**
 * OBSERVER PATTERN: Observer contract.
 * A concrete observer reacts to a status-change event and has no knowledge of
 * Incident internals or of the other observers.
 */
public interface Observer {
    void update(IncidentStatusChangedEvent event);

    String getName();

    String getRole();

    String getRecipient();
}
