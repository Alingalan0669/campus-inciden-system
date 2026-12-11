package com.campus.incident.strategy;

/**
 * STRATEGY PATTERN: Concrete strategy for email notifications.
 * In a real system this would call an email gateway; here it prints a simulation.
 */
public final class EmailNotificationStrategy implements NotificationStrategy {

    @Override
    public void send(String recipient, String message) {
        System.out.println("  +--------------------------------------------------------------------+");
        System.out.println("  | [EMAIL NOTIFICATION]");
        System.out.println("  | To      : " + recipient);
        System.out.println("  | Subject : Campus Incident Status Alert");
        System.out.println("  |--------------------------------------------------------------------");
        for (String line : message.split("\\R")) {
            System.out.println("  | " + line);
        }
        System.out.println("  +--------------------------------------------------------------------+");
        System.out.println();
    }

    @Override
    public String getName() {
        return "Email";
    }
}
