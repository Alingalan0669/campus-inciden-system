package com.campus.incident.app;

import com.campus.incident.observer.DepartmentCoordinator;
import com.campus.incident.observer.ITSupportStaff;
import com.campus.incident.observer.LaboratoryTechnician;
import com.campus.incident.observer.Observer;
import com.campus.incident.service.IncidentService;
import com.campus.incident.strategy.EmailNotificationStrategy;
import com.campus.incident.strategy.NotificationContext;
import com.campus.incident.strategy.NotificationStrategyFactory;
import com.campus.incident.util.InputReader;

import java.util.List;
import java.util.Scanner;

/**
 * Composition root: creates the shared NotificationContext, concrete observers,
 * service, and console UI. This is the only place where implementations are wired.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        // One shared context means a strategy change is immediately visible to every observer.
        NotificationContext notifier = new NotificationContext(new EmailNotificationStrategy());

        List<Observer> observers = List.of(
                new LaboratoryTechnician("Dr. Maya Chen", "lab.technician@campus.edu", notifier),
                new ITSupportStaff("Noah Reyes", "it.support@campus.edu", notifier),
                new DepartmentCoordinator("Grace Villanueva", "dept.coordinator@campus.edu", notifier)
        );

        // OBSERVER PATTERN: observers are injected into the service; Incident stores
        // subscriptions itself and knows nothing about these concrete types.
        IncidentService service = new IncidentService(notifier, observers);
        NotificationStrategyFactory strategyFactory = new NotificationStrategyFactory();

        try (InputReader reader = new InputReader(new Scanner(System.in))) {
            new ConsoleApplication(service, strategyFactory, reader).run();
        } catch (InputReader.EndOfInputException ex) {
            System.out.println();
            System.out.println("Input closed. Goodbye.");
        }
    }
}
