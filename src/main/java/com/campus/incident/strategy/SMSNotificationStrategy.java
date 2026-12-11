package com.campus.incident.strategy;

/**
 * STRATEGY PATTERN: Concrete strategy for SMS notifications.
 * The console output simulates a text-message gateway.
 */
public final class SMSNotificationStrategy implements NotificationStrategy {

    @Override
    public void send(String recipient, String message) {
        System.out.println("  +--------------------------------------------------------------------+");
        System.out.println("  | [SMS NOTIFICATION]");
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
        return "SMS";
    }
}
