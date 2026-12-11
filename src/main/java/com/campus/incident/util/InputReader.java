package com.campus.incident.util;

import java.util.Objects;
import java.util.Scanner;

/**
 * Console input helper with validation loops and a clean end-of-input signal.
 */
public class InputReader implements AutoCloseable {
    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner is required.");
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            throw new EndOfInputException();
        }
        return scanner.nextLine().trim();
    }

    public String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("  [!] Input cannot be blank. Please try again.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String raw = readLine(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  [!] Enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("  [!] Invalid number. Please try again.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String value = readLine(prompt).toLowerCase();
            if (value.equals("y") || value.equals("yes")) {
                return true;
            }
            if (value.equals("n") || value.equals("no")) {
                return false;
            }
            System.out.println("  [!] Please enter 'y' or 'n'.");
        }
    }

    public <E extends Enum<E>> E readEnum(String label, Class<E> enumType) {
        E[] constants = enumType.getEnumConstants();
        if (constants == null || constants.length == 0) {
            throw new IllegalArgumentException(enumType.getSimpleName() + " is not an enum.");
        }

        System.out.println(label + ":");
        for (int i = 0; i < constants.length; i++) {
            System.out.printf("  %d) %s%n", i + 1, constants[i].name());
        }
        int choice = readInt("Select " + label.toLowerCase() + " [1-" + constants.length + "]: ",
                1, constants.length);
        return constants[choice - 1];
    }

    @Override
    public void close() {
        scanner.close();
    }

    /**
     * Signals that the input stream ended (for example, piped input was exhausted).
     */
    public static final class EndOfInputException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private EndOfInputException() {
            super("No more console input is available.");
        }
    }
}
