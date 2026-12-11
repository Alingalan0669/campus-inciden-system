package com.campus.incident.strategy;

/**
 * STRATEGY PATTERN: Concrete strategy for in-app notifications.
 * The console output simulates a push notification inside the campus app.
 */
public final class InAppNotificationStrategy implements NotificationStrategy {

    @Override
    public void send(String recipient, String message) {
        System.out.println("  +--------------------------------------------------------------------+");
        System.out.println("  | [IN-APP NOTIFICATION]");
        System.out.println("  | To      : " + recipient);
        System.out.println("  |--------------------------------------------------------------------");
        for (String line : message.split("\\R")) {
            System.out.println("  | " + line);
        }
        System.out.println("  +--------------------------------------------------------------------+");
        System.out.println();
    }

    @Override
    public String getName() {
        return "In-App";
    }
}
