package com.campus.incident.model;

import com.campus.incident.observer.Observer;
import com.campus.incident.observer.Subject;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * OBSERVER PATTERN: Incident is the concrete Subject.
 * It owns its subscriber list and broadcasts an event when its status changes.
 * It calls only Observer.update(...), never subscriber-specific methods.
 */
public final class Incident implements Subject {
    private final String id;
    private final String title;
    private final String description;
    private final String location;
    private final IncidentPriority priority;
    private final LocalDateTime createdAt;
    private final List<Observer> subscribers = new ArrayList<>();
    private IncidentStatus status;
    private LocalDateTime updatedAt;

    public Incident(String id,
                    String title,
                    String description,
                    String location,
                    IncidentPriority priority) {
        this.id = requireText(id, "Incident ID");
        this.title = requireText(title, "Title");
        this.description = requireText(description, "Description");
        this.location = requireText(location, "Location");
        this.priority = Objects.requireNonNull(priority, "Priority is required.");
        this.status = IncidentStatus.REPORTED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public IncidentPriority getPriority() {
        return priority;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Moves the incident one step forward and notifies all current subscribers.
     */
    public void changeStatus(IncidentStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("New status is required.");
        }
        if (!status.canTransitionTo(newStatus)) {
            String allowed = status.nextStatus().map(Enum::name).orElse("none (final status)");
            throw new IllegalStateException(
                    "Invalid status transition: " + status + " -> " + newStatus
                            + ". Allowed next status: " + allowed + ".");
        }

        IncidentStatus previousStatus = this.status;
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();

        IncidentStatusChangedEvent event = new IncidentStatusChangedEvent(
                id, title, location, priority, previousStatus, newStatus, updatedAt);
        notifyObservers(event);
    }

    @Override
    public void subscribe(Observer observer) {
        Objects.requireNonNull(observer, "Observer is required.");
        if (!subscribers.contains(observer)) {
            subscribers.add(observer);
        }
    }

    @Override
    public void unsubscribe(Observer observer) {
        if (observer != null) {
            subscribers.remove(observer);
        }
    }

    @Override
    public void notifyObservers(IncidentStatusChangedEvent event) {
        Objects.requireNonNull(event, "Event is required.");
        // Iterate over a snapshot so subscription changes during notification are safe.
        for (Observer observer : List.copyOf(subscribers)) {
            try {
                observer.update(event);
            } catch (RuntimeException ex) {
                System.err.println("[Notification error] " + observer.getName()
                        + " could not process " + id + ": " + ex.getMessage());
            }
        }
    }

    public boolean isSubscribed(Observer observer) {
        return observer != null && subscribers.contains(observer);
    }

    public int getSubscriberCount() {
        return subscribers.size();
    }

    public List<Observer> getSubscribers() {
        return List.copyOf(subscribers);
    }

    @Override
    public String toString() {
        return id + " [" + priority + "/" + status + "] " + title;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}
