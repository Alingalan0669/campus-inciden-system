package com.campus.incident.app;

import com.campus.incident.model.Incident;
import com.campus.incident.model.IncidentPriority;
import com.campus.incident.model.IncidentStatus;
import com.campus.incident.observer.LaboratoryTechnician;
import com.campus.incident.observer.Observer;
import com.campus.incident.service.IncidentService;
import com.campus.incident.strategy.NotificationStrategy;
import com.campus.incident.strategy.NotificationStrategyFactory;

/**
 * Runs the required end-to-end scenario without manual input:
 * create -> select strategy -> execute -> subscribe 3 observers ->
 * REPORTED -> IN_PROGRESS -> Lab Technician unsubscribes -> RESOLVED.
 */
public final class DemoRunner {
    private static final String SEPARATOR = "-".repeat(76);

    private final IncidentService service;
    private final NotificationStrategyFactory strategyFactory;

    public DemoRunner(IncidentService service, NotificationStrategyFactory strategyFactory) {
        this.service = service;
        this.strategyFactory = strategyFactory;
    }

    public void run() {
        System.out.println("This automated scenario exercises the complete Strategy + Observer flow.");
        System.out.println("Watch the console blocks to see which channel and which observers receive each alert.");

        NotificationStrategy originalStrategy = service.getNotifier().getStrategy();

        step(1, "CREATE INCIDENT");
        Incident incident = service.createIncident(
                "Chemical spill in Science Laboratory B",
                "A container of hydrochloric acid cracked during a lab session. The area was partially evacuated.",
                "Science Laboratory B, 2nd Floor",
                IncidentPriority.HIGH);
        System.out.println("Created " + incident.getId() + " | " + incident.getPriority()
                + " | " + incident.getStatus());
        System.out.println("Title: " + incident.getTitle());

        step(2, "SELECT NOTIFICATION STRATEGY (Strategy Pattern)");
        NotificationStrategy email = strategyFactory.create(NotificationStrategyFactory.EMAIL);
        service.getNotifier().setStrategy(email);
        System.out.println("Selected strategy: " + email.getName());
        System.out.println("The notifier now delegates every send(...) call to this strategy.");

        step(3, "STRATEGY EXECUTES");
        System.out.println("Sending the initial incident summary through the selected strategy...");
        service.sendIncidentSummary(incident.getId(), "campus.operations@campus.edu");

        step(4, "RESPONDERS SUBSCRIBE (Observer Pattern)");
        Observer labTech = findObserver("Laboratory Technician");
        Observer itSupport = findObserver("IT Support Staff");
        Observer coordinator = findObserver("Department Coordinator");
        subscribeAndReport(incident, labTech);
        subscribeAndReport(incident, itSupport);
        subscribeAndReport(incident, coordinator);
        System.out.println("Subscribers for " + incident.getId() + ": "
                + incident.getSubscriberCount() + " (all three responders).");

        step(5, "STATUS CHANGE: REPORTED -> IN_PROGRESS");
        int notified = incident.getSubscriberCount();
        service.updateIncidentStatus(incident.getId(), IncidentStatus.IN_PROGRESS);
        System.out.println(">> Status is now " + incident.getStatus() + ".");
        System.out.println(">> The Incident Subject notified all " + notified
                + " subscribers through " + service.getNotifier().getStrategyName() + ".");

        step(6, "LAB TECHNICIAN UNSUBSCRIBES");
        service.unsubscribe(incident.getId(), labTech);
        System.out.println(labTech.getName() + " (" + labTech.getRole() + ") unsubscribed from "
                + incident.getId() + ".");
        System.out.println("Remaining subscribers: " + describeSubscribers(incident));
        System.out.println("The lab technician will not receive the next status change.");

        step(7, "SWAP STRATEGY AT RUNTIME: Email -> SMS");
        NotificationStrategy sms = strategyFactory.create(NotificationStrategyFactory.SMS);
        service.getNotifier().setStrategy(sms);
        System.out.println("Selected strategy: " + sms.getName());
        System.out.println("Incident and observer classes were not modified - only the context strategy changed.");

        step(8, "STATUS CHANGE: IN_PROGRESS -> RESOLVED");
        int remaining = incident.getSubscriberCount();
        service.updateIncidentStatus(incident.getId(), IncidentStatus.RESOLVED);
        System.out.println(">> Status is now " + incident.getStatus() + ".");
        System.out.println(">> Only the " + remaining + " remaining subscribers were notified (via "
                + service.getNotifier().getStrategyName() + ").");
        System.out.println(">> " + labTech.getName() + " was correctly excluded.");

        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("DEMO COMPLETE");
        System.out.println("  Final incident status : " + incident.getStatus());
        System.out.println("  Final subscribers     : " + describeSubscribers(incident));
        System.out.println("  Notifications used    : Email for IN_PROGRESS, SMS for RESOLVED");
        System.out.println(SEPARATOR);

        service.getNotifier().setStrategy(originalStrategy);
        System.out.println("Restored the previously active strategy: "
                + service.getNotifier().getStrategyName());
    }

    private void subscribeAndReport(Incident incident, Observer observer) {
        boolean subscribed = service.subscribe(incident.getId(), observer);
        System.out.println((subscribed ? "+ Subscribed: " : "  Already subscribed: ")
                + observer.getName() + " (" + observer.getRole() + ")");
    }

    private Observer findObserver(String role) {
        return service.findObserverByRole(role)
                .orElseThrow(() -> new IllegalStateException("Observer not found for role: " + role));
    }

    private String describeSubscribers(Incident incident) {
        if (incident.getSubscriberCount() == 0) {
            return "(none)";
        }
        return incident.getSubscribers().stream()
                .map(observer -> observer.getName() + " - " + observer.getRole())
                .reduce((left, right) -> left + ", " + right)
                .orElse("(none)");
    }

    private void step(int number, String title) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("STEP " + number + " - " + title);
        System.out.println(SEPARATOR);
    }
}
