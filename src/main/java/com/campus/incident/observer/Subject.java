package com.campus.incident.observer;

import com.campus.incident.model.IncidentStatusChangedEvent;

/**
 * OBSERVER PATTERN: Subject contract.
 * Incident is the concrete subject that owns its subscriber list.
 */
public interface Subject {
    void subscribe(Observer observer);

    void unsubscribe(Observer observer);

    void notifyObservers(IncidentStatusChangedEvent event);
}
