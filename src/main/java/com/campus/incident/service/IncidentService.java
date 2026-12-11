package com.campus.incident.service;

import com.campus.incident.model.Incident;
import com.campus.incident.model.IncidentPriority;
import com.campus.incident.model.IncidentStatus;
import com.campus.incident.observer.Observer;
import com.campus.incident.strategy.NotificationContext;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Application service that coordinates incidents, the observer catalog, and
 * notifications. It is the boundary used by the console UI and demo runner.
 */
public class IncidentService {
    private final NotificationContext notifier;
    private final List<Observer> observerCatalog;
    private final Map<String, Incident> incidents = new LinkedHashMap<>();
    private int nextIncidentNumber = 1;

    public IncidentService(NotificationContext notifier, List<Observer> observerCatalog) {
        this.notifier = Objects.requireNonNull(notifier, "NotificationContext is required.");
        this.observerCatalog = List.copyOf(Objects.requireNonNull(observerCatalog, "Observer catalog is required."));
    }

    public Incident createIncident(String title,
                                   String description,
                                   String location,
                                   IncidentPriority priority) {
        String id = String.format("INC-%04d", nextIncidentNumber++);
        Incident incident = new Incident(id, title, description, location, priority);
        incidents.put(incident.getId(), incident);
        return incident;
    }

    public List<Incident> getAllIncidents() {
        return List.copyOf(incidents.values());
    }

    public Optional<Incident> findIncident(String incidentId) {
        if (incidentId == null || incidentId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(incidents.get(incidentId.trim()));
    }

    public Incident updateIncidentStatus(String incidentId, IncidentStatus newStatus) {
        // Status change triggers Incident.notifyObservers(...) automatically.
        Incident incident = requireIncident(incidentId);
        incident.changeStatus(newStatus);
        return incident;
    }

    public boolean subscribe(String incidentId, Observer observer) {
        Incident incident = requireIncident(incidentId);
        Objects.requireNonNull(observer, "Observer is required.");
        if (incident.isSubscribed(observer)) {
            return false;
        }
        incident.subscribe(observer);
        return true;
    }

    public boolean unsubscribe(String incidentId, Observer observer) {
        Incident incident = requireIncident(incidentId);
        Objects.requireNonNull(observer, "Observer is required.");
        if (!incident.isSubscribed(observer)) {
            return false;
        }
        incident.unsubscribe(observer);
        return true;
    }

    public List<Observer> getSubscribedObservers(String incidentId) {
        return requireIncident(incidentId).getSubscribers();
    }

    public List<Observer> getObserverCatalog() {
        return observerCatalog;
    }

    public Optional<Observer> findObserverByRole(String role) {
        if (role == null) {
            return Optional.empty();
        }
        return observerCatalog.stream()
                .filter(observer -> observer.getRole().equalsIgnoreCase(role))
                .findFirst();
    }

    /**
     * Sends a one-off summary through the currently selected strategy.
     * This demonstrates strategy execution independently of status changes.
     */
    public void sendIncidentSummary(String incidentId, String recipient) {
        Incident incident = requireIncident(incidentId);
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("Recipient is required.");
        }

        String message = """
                Campus incident summary
                ID          : %s
                Title       : %s
                Description : %s
                Location    : %s
                Priority    : %s
                Status      : %s
                Subscribers : %d
                """.formatted(
                incident.getId(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getLocation(),
                incident.getPriority(),
                incident.getStatus(),
                incident.getSubscriberCount());

        notifier.send(recipient, message);
    }

    public NotificationContext getNotifier() {
        return notifier;
    }

    private Incident requireIncident(String incidentId) {
        return findIncident(incidentId)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found: " + incidentId));
    }
}
