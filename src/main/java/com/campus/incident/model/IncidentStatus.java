package com.campus.incident.model;

import java.util.Optional;

/**
 * Lifecycle of an incident: REPORTED -> IN_PROGRESS -> RESOLVED.
 * Transitions are intentionally limited to one forward step.
 */
public enum IncidentStatus {
    REPORTED,
    IN_PROGRESS,
    RESOLVED;

    public Optional<IncidentStatus> nextStatus() {
        int nextIndex = ordinal() + 1;
        if (nextIndex >= values().length) {
            return Optional.empty();
        }
        return Optional.of(values()[nextIndex]);
    }

    public boolean isFinal() {
        return nextStatus().isEmpty();
    }

    public boolean canTransitionTo(IncidentStatus target) {
        return target != null && nextStatus().filter(next -> next == target).isPresent();
    }
}
