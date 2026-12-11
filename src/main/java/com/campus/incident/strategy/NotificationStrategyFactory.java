package com.campus.incident.strategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Creates notification strategies for the menu. Keeping creation here means the
 * main/management classes never use if/else or switch on a notification type.
 * New channels can be added by registering another supplier.
 */
public final class NotificationStrategyFactory {
    public static final String EMAIL = "email";
    public static final String SMS = "sms";
    public static final String IN_APP = "in_app";

    public record StrategyOption(String key, String name, String description) {
    }

    private record Registration(String name,
                                String description,
                                Supplier<NotificationStrategy> supplier) {
    }

    private final Map<String, Registration> registrations = new LinkedHashMap<>();

    public NotificationStrategyFactory() {
        register(EMAIL, "Email", "Simulated email delivery", EmailNotificationStrategy::new);
        register(SMS, "SMS", "Simulated text-message delivery", SMSNotificationStrategy::new);
        register(IN_APP, "In-App", "Simulated campus app push notification", InAppNotificationStrategy::new);
    }

    public void register(String key,
                         String name,
                         String description,
                         Supplier<NotificationStrategy> supplier) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Strategy key is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Strategy name is required.");
        }
        registrations.put(key.trim(), new Registration(
                name.trim(),
                description == null ? "" : description.trim(),
                Objects.requireNonNull(supplier, "Strategy supplier is required.")));
    }

    public NotificationStrategy create(String key) {
        Registration registration = registrations.get(key);
        if (registration == null) {
            throw new IllegalArgumentException("Unknown notification strategy: " + key);
        }
        return registration.supplier().get();
    }

    public List<StrategyOption> getOptions() {
        return registrations.entrySet().stream()
                .map(entry -> new StrategyOption(
                        entry.getKey(),
                        entry.getValue().name(),
                        entry.getValue().description()))
                .toList();
    }

    public String getDefaultKey() {
        return EMAIL;
    }
}
