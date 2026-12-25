package com.loubalab.loukey;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.Timer;

/** Plays Lou's sprite strip. It only ever learns the password length, never the password. */
final class LouAnimation extends JComponent {
    static final int FRAME_WIDTH = 96;
    static final int FRAME_HEIGHT = 64;
    static final int[] DURATIONS = {720, 90, 100, 70, 60, 70, 60, 70, 60, 70, 60, 140, 85, 90, 210, 580, 200};

    static final int TYPING_SOUND_FRAME = 3;
    static final int FINISH_SOUND_FRAME = 12;

    private final int scale;
    private final boolean soundEnabled;
    private final BufferedImage strip = loadStrip();
    private final Timer timer = new Timer(0, event -> advance());
    private int[] sequence = {0};
    private int position;
    private LouSound sound;

    LouAnimation(int scale, boolean soundEnabled) {
        this.scale = scale;
        this.soundEnabled = soundEnabled;
        setPreferredSize(new Dimension(FRAME_WIDTH * scale, FRAME_HEIGHT * scale));
        timer.setRepeats(false);
    }

    /** Wake, type (one extra loop per 32 characters), Enter, proud, exhausted, then rest. */
    static int[] sequence(int length) {
        IntStream typing = IntStream.range(0, (length + 31) / 32).flatMap(loop -> IntStream.rangeClosed(3, 10));
        IntStream ending = IntStream.concat(IntStream.rangeClosed(11, 16), IntStream.of(0));
        return IntStream.concat(IntStream.of(1, 2), IntStream.concat(typing, ending)).toArray();
    }

    /** How much of the password Lou has typed, from 0 to 1. */
    static double typedFraction(int length, long elapsedMillis) {
        int wake = DURATIONS[1] + DURATIONS[2];
        int typing = IntStream.of(sequence(length)).filter(frame -> frame >= 3 && frame <= 10)
                .map(frame -> DURATIONS[frame]).sum();
        return Math.clamp((elapsedMillis - wake) / (double) typing, 0, 1);
    }

    static BufferedImage loadStrip() {
        try (var input = LouAnimation.class.getResourceAsStream("/lou.png")) {
            if (input == null) throw new IllegalStateException("lou.png is missing");
            return ImageIO.read(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    void play(int length) {
        stop();
        if (soundEnabled) sound = new LouSound();
        sequence = sequence(length);
        show(0);
    }

    boolean isPlaying() {
        return position < sequence.length - 1;
    }

    void stop() {
        timer.stop();
        if (sound != null) {
            sound.close();
            sound = null;
        }
    }

    private void advance() {
        show(position + 1);
    }

    private void show(int newPosition) {
        position = newPosition;
        repaint();
        if (position < sequence.length - 1) {
            int frame = sequence[position];
            if (sound != null && frame == TYPING_SOUND_FRAME) sound.play(LouSound.TYPING);
            if (sound != null && frame == FINISH_SOUND_FRAME) sound.play(LouSound.FINISH);
            timer.setInitialDelay(DURATIONS[frame]);
            timer.restart();
        } else {
            stop();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int width = FRAME_WIDTH * scale;
            int height = FRAME_HEIGHT * scale;
            int x = (getWidth() - width) / 2;
            int y = (getHeight() - height) / 2;
            int sourceX = sequence[position] * FRAME_WIDTH;
            g.drawImage(strip, x, y, x + width, y + height, sourceX, 0, sourceX + FRAME_WIDTH, FRAME_HEIGHT, null);
        } finally {
            g.dispose();
        }
    }
}
