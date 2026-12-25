package com.loubalab.loukey;

import com.loubalab.loukey.PasswordGenerator.Group;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

public final class LouKeyTest {
    public static void main(String[] args) throws Exception {
        everyGroupCombinationIsCoveredAndPure();
        invalidInputIsRejected();
        samplingIsUniform();
        savedConfigIsValidated();
        animationMatchesStrip();
        soundsMatchAnimation();
        panelMasksRevealsAndClears();
        System.out.println("All LouKey tests passed");
    }

    private static void everyGroupCombinationIsCoveredAndPure() {
        for (int mask = 1; mask < 16; mask++) {
            Set<Group> groups = EnumSet.noneOf(Group.class);
            for (Group group : Group.values()) if ((mask >> group.ordinal() & 1) == 1) groups.add(group);
            for (int length : new int[] {8, 24, 128}) {
                for (int run = 0; run < 200; run++) {
                    String password = PasswordGenerator.generate(length, groups);
                    check(password.length() == length, "wrong length");
                    check(PasswordGenerator.coversAll(password, groups), "selected group missing");
                    check(password.chars().allMatch(c -> groups.stream().anyMatch(g -> g.chars.indexOf(c) >= 0)),
                            "character from an unselected group");
                }
            }
        }
    }

    private static void invalidInputIsRejected() {
        rejects(7, EnumSet.allOf(Group.class));
        rejects(129, EnumSet.allOf(Group.class));
        rejects(24, EnumSet.noneOf(Group.class));
    }

    private static void rejects(int length, Set<Group> groups) {
        try {
            PasswordGenerator.generate(length, groups);
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("invalid input accepted");
    }

    private static void samplingIsUniform() {
        int[] counts = new int[10];
        int passwords = 10_000;
        for (int i = 0; i < passwords; i++) {
            PasswordGenerator.generate(128, EnumSet.of(Group.DIGITS)).chars().forEach(c -> counts[c - '0']++);
        }
        double expected = passwords * 128 / 10.0;
        double chiSquare = Arrays.stream(counts).mapToDouble(n -> (n - expected) * (n - expected) / expected).sum();
        // 9 degrees of freedom: a fair generator exceeds 60 less than once in a hundred million runs.
        check(chiSquare < 60, "digits are not uniform: " + chiSquare);
    }

    private static void savedConfigIsValidated() {
        PasswordConfig custom = new PasswordConfig(40, EnumSet.of(Group.UPPERCASE, Group.DIGITS));
        check(PasswordConfig.parse(40, custom.groupNames()).equals(custom), "config does not round-trip");
        check(PasswordConfig.parse(7, "").equals(PasswordConfig.DEFAULT), "short length or no groups accepted");
        check(PasswordConfig.parse(999, "nonsense").equals(PasswordConfig.DEFAULT), "bad saved config accepted");
    }

    private static void animationMatchesStrip() {
        BufferedImage strip = LouAnimation.loadStrip();
        check(strip.getWidth() == LouAnimation.DURATIONS.length * LouAnimation.FRAME_WIDTH, "strip width");
        check(strip.getHeight() == LouAnimation.FRAME_HEIGHT, "strip height");
        check(strip.getColorModel().hasAlpha(), "strip is not transparent");
        check(Arrays.equals(LouAnimation.sequence(24),
                new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 0}), "default sequence");
        check(LouAnimation.sequence(33).length == 17 + 8, "longer passwords repeat typing");
        check(LouAnimation.sequence(128).length == 17 + 24, "longest sequence");
        check(LouAnimation.typedFraction(24, 0) == 0, "typing starts early");
        check(LouAnimation.typedFraction(24, 190 + 260) == 0.5, "typing midpoint");
        check(LouAnimation.typedFraction(128, 60_000) == 1, "typing never ends");
    }

    private static void soundsMatchAnimation() throws Exception {
        int typingLoop = Arrays.stream(LouAnimation.DURATIONS, 3, 11).sum();
        check(millis(LouSound.TYPING) == typingLoop, "typing sound does not fit one typing loop");
        check(millis(LouSound.FINISH) <= Arrays.stream(LouAnimation.DURATIONS, 12, 17).sum(), "finish sound is cut off");
        try (var typing = LouSound.load(LouSound.TYPING); var finish = LouSound.load(LouSound.FINISH)) {
            check(typing.getFormat().matches(finish.getFormat()), "sounds need the same format");
        }
        for (int length : new int[] {8, 32, 33, 128}) {
            int[] frames = LouAnimation.sequence(length);
            check(Arrays.stream(frames).filter(f -> f == LouAnimation.TYPING_SOUND_FRAME).count() == (length + 31) / 32,
                    "typing sound must start once per loop");
            check(Arrays.stream(frames).filter(f -> f == LouAnimation.FINISH_SOUND_FRAME).count() == 1,
                    "finish sound must play once");
        }
    }

    private static long millis(String resource) throws Exception {
        try (var sound = LouSound.load(resource)) {
            return Math.round(sound.getFrameLength() * 1000 / sound.getFormat().getFrameRate());
        }
    }

    private static void panelMasksRevealsAndClears() {
        LouKeyPanel panel = new LouKeyPanel(PasswordConfig.DEFAULT, false);
        check(!panel.copy.isEnabled(), "copy enabled before generating");
        panel.generate.doClick();
        check(panel.password.getPassword().length == 24, "default length");
        check(panel.password.echoCharIsSet(), "password visible by default");
        panel.reveal.doClick();
        check(!panel.password.echoCharIsSet(), "reveal did not work");
        panel.reveal.doClick();
        check(panel.password.echoCharIsSet(), "hide did not work");
        panel.options.groups.values().forEach(box -> box.doClick());
        check(!panel.generate.isEnabled(), "generate enabled with no groups");
        panel.clear();
        check(panel.password.getPassword().length == 0 && !panel.copy.isEnabled(), "password kept after close");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
