package com.campus.incident.app;

import com.campus.incident.model.Incident;
import com.campus.incident.model.IncidentPriority;
import com.campus.incident.model.IncidentStatus;
import com.campus.incident.observer.Observer;
import com.campus.incident.service.IncidentService;
import com.campus.incident.strategy.NotificationStrategy;
import com.campus.incident.strategy.NotificationStrategyFactory;
import com.campus.incident.strategy.NotificationStrategyFactory.StrategyOption;
import com.campus.incident.util.InputReader;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Console UI. All incident operations go through IncidentService; all
 * notification-channel selection goes through NotificationStrategyFactory.
 */
public final class ConsoleApplication {
    private static final String SEPARATOR = "=".repeat(76);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final IncidentService service;
    private final NotificationStrategyFactory strategyFactory;
    private final InputReader reader;
    private boolean running = true;

    public ConsoleApplication(IncidentService service,
                              NotificationStrategyFactory strategyFactory,
                              InputReader reader) {
        this.service = service;
        this.strategyFactory = strategyFactory;
        this.reader = reader;
    }

    public void run() {
        printBanner();
        while (running) {
            printMenu();
            int choice = reader.readInt("Select an option: ", 1, 8);
            System.out.println();
            try {
                switch (choice) {
                    case 1 -> createIncident();
                    case 2 -> viewAllIncidents();
                    case 3 -> updateIncidentStatus();
                    case 4 -> manageSubscribers();
                    case 5 -> sendIncidentSummary();
                    case 6 -> changeNotificationStrategy();
                    case 7 -> runDemoScenario();
                    case 8 -> exit();
                    default -> printError("Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                printError(ex.getMessage());
            }
        }
    }

    private void printBanner() {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("  CAMPUS INCIDENT NOTIFICATION & RESPONSE MANAGEMENT SYSTEM");
        System.out.println("  Design patterns: Strategy (notifications) + Observer (status alerts)");
        System.out.println(SEPARATOR);
        System.out.println("  Active notification strategy: " + service.getNotifier().getStrategyName());
        System.out.println("  Tip: choose option 7 to run the complete automated demo.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("  Main Menu");
        System.out.println("  ---------------------------------------------------------------");
        System.out.println("  1) Create incident");
        System.out.println("  2) View all incidents");
        System.out.println("  3) Update incident status");
        System.out.println("  4) Manage incident subscribers");
        System.out.println("  5) Send incident summary notification");
        System.out.println("  6) Change notification strategy");
        System.out.println("  7) Run demo scenario");
        System.out.println("  8) Exit");
        System.out.println("  ---------------------------------------------------------------");
        System.out.println("  Notification strategy: " + service.getNotifier().getStrategyName());
    }

    private void createIncident() {
        printSection("Create Incident");
        String title = reader.readRequired("Title: ");
        String description = reader.readRequired("Description: ");
        String location = reader.readRequired("Location: ");
        IncidentPriority priority = reader.readEnum("Priority", IncidentPriority.class);

        Incident incident = service.createIncident(title, description, location, priority);
        System.out.println();
        System.out.println("[OK] Incident created: " + incident.getId());
        System.out.printf("     Status: %s (auto-assigned)%n", incident.getStatus());
        System.out.println("     Next: subscribe responders (option 4), then update the status (option 3).");
    }

    private void viewAllIncidents() {
        printSection("All Incidents");
        List<Incident> incidents = service.getAllIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents have been reported yet.");
            return;
        }

        for (int i = 0; i < incidents.size(); i++) {
            Incident incident = incidents.get(i);
            System.out.println("  [" + (i + 1) + "] " + incident.getId());
            System.out.println("      Title       : " + incident.getTitle());
            System.out.println("      Description : " + incident.getDescription());
            System.out.println("      Location    : " + incident.getLocation());
            System.out.println("      Priority    : " + incident.getPriority());
            System.out.println("      Status      : " + incident.getStatus());
            System.out.println("      Subscribers : " + incident.getSubscriberCount());
            System.out.println("      Created     : " + incident.getCreatedAt().format(TIMESTAMP));
            System.out.println("      Updated     : " + incident.getUpdatedAt().format(TIMESTAMP));
            System.out.println("      ---------------------------------------------------------");
        }
    }

    private void updateIncidentStatus() {
        printSection("Update Incident Status");
        Incident incident = promptIncidentSelection("Select an incident to update");
        if (incident == null) {
            return;
        }

        if (incident.getStatus().isFinal()) {
            System.out.println("Incident " + incident.getId() + " is already RESOLVED. No further transitions are allowed.");
            return;
        }

        IncidentStatus nextStatus = incident.getStatus().nextStatus().orElseThrow();
        System.out.println("  Incident : " + incident.getId() + " - " + incident.getTitle());
        System.out.println("  Current  : " + incident.getStatus());
        System.out.println("  Next     : " + nextStatus);
        System.out.println("  Subscribers: " + incident.getSubscriberCount());

        if (!reader.readYesNo("Advance status to " + nextStatus + "? (y/n): ")) {
            System.out.println("Status update cancelled.");
            return;
        }

        int notifiedCount = incident.getSubscriberCount();
        // Observer notifications are emitted from inside Incident.changeStatus(...).
        service.updateIncidentStatus(incident.getId(), nextStatus);
        System.out.println();
        System.out.println("[OK] " + incident.getId() + " is now " + incident.getStatus() + ".");
        if (notifiedCount == 0) {
            System.out.println("     No subscribers were subscribed, so no observer notifications were sent.");
        } else {
            System.out.println("     " + notifiedCount + " subscriber(s) were notified through "
                    + service.getNotifier().getStrategyName() + ".");
        }
    }

    private void manageSubscribers() {
        printSection("Manage Incident Subscribers");
        Incident incident = promptIncidentSelection("Select an incident to manage");
        if (incident == null) {
            return;
        }

        boolean managing = true;
        while (managing) {
            printSubscriberState(incident);
            List<Observer> catalog = service.getObserverCatalog();
            System.out.println("  Available responders:");
            for (int i = 0; i < catalog.size(); i++) {
                Observer observer = catalog.get(i);
                String marker = incident.isSubscribed(observer) ? " [SUBSCRIBED]" : "";
                System.out.printf("    %d) %s - %s <%s>%s%n",
                        i + 1, observer.getName(), observer.getRole(), observer.getRecipient(), marker);
            }
            System.out.println();
            System.out.println("  1) Subscribe a responder");
            System.out.println("  2) Unsubscribe a responder");
            System.out.println("  0) Back to main menu");

            int action = reader.readInt("Select action: ", 0, 2);
            if (action == 0) {
                managing = false;
            } else if (action == 1) {
                changeSubscription(incident, true);
            } else {
                changeSubscription(incident, false);
            }
        }
    }

    private void changeSubscription(Incident incident, boolean subscribe) {
        List<Observer> catalog = service.getObserverCatalog();
        int index = reader.readInt("Responder number [1-" + catalog.size() + "]: ",
                1, catalog.size());
        Observer observer = catalog.get(index - 1);

        boolean changed = subscribe
                ? service.subscribe(incident.getId(), observer)
                : service.unsubscribe(incident.getId(), observer);

        System.out.println();
        if (subscribe) {
            if (changed) {
                System.out.println("[OK] " + observer.getName() + " subscribed to " + incident.getId() + ".");
                System.out.println("     This responder will receive future status changes.");
            } else {
                System.out.println(observer.getName() + " is already subscribed to " + incident.getId() + ".");
            }
        } else {
            if (changed) {
                System.out.println("[OK] " + observer.getName() + " unsubscribed from " + incident.getId() + ".");
                System.out.println("     This responder will NOT receive future status changes.");
            } else {
                System.out.println(observer.getName() + " is not subscribed to " + incident.getId() + ".");
            }
        }
    }

    private void printSubscriberState(Incident incident) {
        System.out.println("  Incident : " + incident.getId() + " - " + incident.getTitle());
        System.out.println("  Status   : " + incident.getStatus());
        List<Observer> subscribers = incident.getSubscribers();
        System.out.println("  Current subscribers (" + subscribers.size() + "):");
        if (subscribers.isEmpty()) {
            System.out.println("    (none)");
        } else {
            for (Observer subscriber : subscribers) {
                System.out.println("    - " + subscriber.getName() + " (" + subscriber.getRole() + ")");
            }
        }
        System.out.println();
    }

    private void sendIncidentSummary() {
        printSection("Send Incident Summary Notification");
        Incident incident = promptIncidentSelection("Select an incident to send");
        if (incident == null) {
            return;
        }

        String recipient = reader.readRequired("Recipient address/handle: ");
        service.sendIncidentSummary(incident.getId(), recipient);
        System.out.println("[OK] Summary for " + incident.getId() + " sent through the "
                + service.getNotifier().getStrategyName() + " strategy.");
    }

    private void changeNotificationStrategy() {
        printSection("Change Notification Strategy");
        System.out.println("  Current strategy: " + service.getNotifier().getStrategyName());
        System.out.println();

        List<StrategyOption> options = strategyFactory.getOptions();
        for (int i = 0; i < options.size(); i++) {
            StrategyOption option = options.get(i);
            System.out.printf("  %d) %-8s - %s%n", i + 1, option.name(), option.description());
        }

        int choice = reader.readInt("Select notification strategy [1-" + options.size() + "]: ",
                1, options.size());
        NotificationStrategy selected = strategyFactory.create(options.get(choice - 1).key());
        service.getNotifier().setStrategy(selected);

        System.out.println();
        System.out.println("[OK] Notification strategy changed to " + selected.getName() + ".");
        System.out.println("     Existing observers and incidents automatically use the new strategy.");
    }

    private void runDemoScenario() {
        printSection("Automated Demo Scenario");
        new DemoRunner(service, strategyFactory).run();
    }

    private Incident promptIncidentSelection(String heading) {
        List<Incident> incidents = service.getAllIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents are available. Create an incident first.");
            return null;
        }

        System.out.println(heading + ":");
        for (int i = 0; i < incidents.size(); i++) {
            Incident incident = incidents.get(i);
            System.out.printf("  %d) %s | %-6s | %-11s | %s%n",
                    i + 1,
                    incident.getId(),
                    incident.getPriority(),
                    incident.getStatus(),
                    incident.getTitle());
        }
        int index = reader.readInt("Select incident [1-" + incidents.size() + "]: ",
                1, incidents.size());
        return incidents.get(index - 1);
    }

    private void exit() {
        running = false;
        System.out.println("Goodbye. Stay safe on campus.");
    }

    private void printSection(String title) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("  " + title);
        System.out.println(SEPARATOR);
    }

    private void printError(String message) {
        System.out.println("  [!] " + message);
    }
}
