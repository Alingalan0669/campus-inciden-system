package com.campus.incident.observer;

import com.campus.incident.model.IncidentStatusChangedEvent;
import com.campus.incident.strategy.NotificationContext;

/**
 * Concrete Observer: laboratory responder.
 */
public final class LaboratoryTechnician extends AbstractIncidentObserver {

    public LaboratoryTechnician(String name, String recipient, NotificationContext notifier) {
        super(name, "Laboratory Technician", recipient, notifier);
    }

    @Override
    protected String formatMessage(IncidentStatusChangedEvent event) {
        return "Incident " + event.getIncidentId() + " (\"" + event.getTitle() + "\") at "
                + event.getLocation() + " changed status: " + event.getTransition() + "."
                + "\nPriority: " + event.getPriority()
                + "\nLab action: review the laboratory safety protocol and prepare containment/cleanup support."
                + "\nResponder: " + getName();
    }
}
