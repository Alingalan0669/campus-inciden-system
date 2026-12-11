package com.campus.incident.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable snapshot passed from the Incident (Subject) to its Observers.
 * Observers receive only what they need and never depend on Incident internals.
 */
public final class IncidentStatusChangedEvent {
    private final String incidentId;
    private final String title;
    private final String location;
    private final IncidentPriority priority;
    private final IncidentStatus previousStatus;
    private final IncidentStatus newStatus;
    private final LocalDateTime occurredAt;

    public IncidentStatusChangedEvent(String incidentId,
                                      String title,
                                      String location,
                                      IncidentPriority priority,
                                      IncidentStatus previousStatus,
                                      IncidentStatus newStatus,
                                      LocalDateTime occurredAt) {
        this.incidentId = Objects.requireNonNull(incidentId, "Incident ID is required.");
        this.title = Objects.requireNonNull(title, "Title is required.");
        this.location = Objects.requireNonNull(location, "Location is required.");
        this.priority = Objects.requireNonNull(priority, "Priority is required.");
        this.previousStatus = Objects.requireNonNull(previousStatus, "Previous status is required.");
        this.newStatus = Objects.requireNonNull(newStatus, "New status is required.");
        this.occurredAt = Objects.requireNonNull(occurredAt, "Timestamp is required.");
    }

    public String getIncidentId() {
        return incidentId;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public IncidentPriority getPriority() {
        return priority;
    }

    public IncidentStatus getPreviousStatus() {
        return previousStatus;
    }

    public IncidentStatus getNewStatus() {
        return newStatus;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public String getTransition() {
        return previousStatus + " -> " + newStatus;
    }
}
