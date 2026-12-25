package com.loubalab.loukey;

import com.intellij.ide.util.PropertiesComponent;
import com.loubalab.loukey.PasswordGenerator.Group;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** The saved password options. Passwords themselves are never saved. */
record PasswordConfig(int length, Set<Group> groups) {
    static final PasswordConfig DEFAULT =
            new PasswordConfig(PasswordGenerator.DEFAULT_LENGTH, EnumSet.allOf(Group.class));
    private static final String LENGTH_KEY = "com.loubalab.loukey.length";
    private static final String GROUPS_KEY = "com.loubalab.loukey.groups";

    static PasswordConfig load() {
        PropertiesComponent saved = PropertiesComponent.getInstance();
        return parse(saved.getInt(LENGTH_KEY, DEFAULT.length), saved.getValue(GROUPS_KEY, ""));
    }

    void save() {
        PropertiesComponent saved = PropertiesComponent.getInstance();
        saved.setValue(LENGTH_KEY, length, DEFAULT.length);
        saved.setValue(GROUPS_KEY, groupNames());
    }

    /** Saved values can be edited by hand, so anything unusable falls back to the defaults. */
    static PasswordConfig parse(int length, String groupNames) {
        List<String> names = List.of(groupNames.split(","));
        Set<Group> groups = Arrays.stream(Group.values()).filter(group -> names.contains(group.name()))
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Group.class)));
        boolean validLength = length >= PasswordGenerator.MIN_LENGTH && length <= PasswordGenerator.MAX_LENGTH;
        return new PasswordConfig(validLength ? length : DEFAULT.length, groups.isEmpty() ? DEFAULT.groups : groups);
    }

    String groupNames() {
        return groups.stream().map(Group::name).collect(Collectors.joining(","));
    }

    String generate() {
        return PasswordGenerator.generate(length, groups);
    }
}
