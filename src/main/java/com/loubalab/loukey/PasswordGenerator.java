package com.loubalab.loukey;

import java.security.SecureRandom;
import java.util.Set;

final class PasswordGenerator {
    static final int MIN_LENGTH = 8;
    static final int MAX_LENGTH = 128;
    static final int DEFAULT_LENGTH = 24;

    enum Group {
        LOWERCASE("a-z", "abcdefghijklmnopqrstuvwxyz"),
        UPPERCASE("A-Z", "ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
        DIGITS("0-9", "0123456789"),
        SYMBOLS("!@#", "!@#$%^&*()-_=+[]{};:,.?/");

        final String label;
        final String chars;

        Group(String label, String chars) {
            this.label = label;
            this.chars = chars;
        }
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordGenerator() {}

    static String generate(int length, Set<Group> groups) {
        if (length < MIN_LENGTH || length > MAX_LENGTH) throw new IllegalArgumentException("Length out of range");
        if (groups.isEmpty()) throw new IllegalArgumentException("Select at least one group");

        StringBuilder alphabet = new StringBuilder();
        for (Group group : groups) alphabet.append(group.chars);

        // Redrawing the whole password keeps every valid password equally likely; patching in missing groups would not.
        while (true) {
            StringBuilder password = new StringBuilder(length);
            for (int i = 0; i < length; i++) password.append(alphabet.charAt(RANDOM.nextInt(alphabet.length())));
            if (coversAll(password, groups)) return password.toString();
        }
    }

    static boolean coversAll(CharSequence password, Set<Group> groups) {
        return groups.stream().allMatch(group -> password.chars().anyMatch(c -> group.chars.indexOf(c) >= 0));
    }
}
