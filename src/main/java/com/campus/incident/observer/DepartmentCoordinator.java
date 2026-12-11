package com.campus.incident.observer;

import com.campus.incident.model.IncidentStatusChangedEvent;
import com.campus.incident.strategy.NotificationContext;

/**
 * Concrete Observer: department coordinator.
 */
public final class DepartmentCoordinator extends AbstractIncidentObserver {

    public DepartmentCoordinator(String name, String recipient, NotificationContext notifier) {
        super(name, "Department Coordinator", recipient, notifier);
    }

    @Override
    protected String formatMessage(IncidentStatusChangedEvent event) {
        return "Incident " + event.getIncidentId() + " (\"" + event.getTitle() + "\") at "
                + event.getLocation() + " changed status: " + event.getTransition() + "."
                + "\nPriority: " + event.getPriority()
                + "\nCoordinator action: inform the department head, track the response, and prepare a stakeholder update."
                + "\nResponder: " + getName();
    }
}
