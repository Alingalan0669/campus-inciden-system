package com.campus.incident.observer;

import com.campus.incident.model.IncidentStatusChangedEvent;
import com.campus.incident.strategy.NotificationContext;

/**
 * Concrete Observer: IT support responder.
 */
public final class ITSupportStaff extends AbstractIncidentObserver {

    public ITSupportStaff(String name, String recipient, NotificationContext notifier) {
        super(name, "IT Support Staff", recipient, notifier);
    }

    @Override
    protected String formatMessage(IncidentStatusChangedEvent event) {
        return "Incident " + event.getIncidentId() + " (\"" + event.getTitle() + "\") at "
                + event.getLocation() + " changed status: " + event.getTransition() + "."
                + "\nPriority: " + event.getPriority()
                + "\nIT action: check affected network, devices, and access systems; prepare a service update if needed."
                + "\nResponder: " + getName();
    }
}
