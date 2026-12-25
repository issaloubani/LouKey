package com.loubalab.loukey;

import java.io.BufferedInputStream;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Bundled sounds for one run of the animation, played on their own thread so the UI never waits.
 * Not a Clip: retriggering a Clip as it ends can drop the sound, and closing one can block for two seconds.
 */
final class LouSound {
    static final String TYPING = "/typing.wav";
    static final String FINISH = "/finish.wav";
    private static final int CHUNK_MILLIS = 20;

    private String next;
    private boolean closed;

    LouSound() {
        Thread thread = new Thread(this::run, "LouKey sound");
        thread.setDaemon(true);
        thread.start();
    }

    /** Starts a sound, replacing the one that is playing. */
    synchronized void play(String sound) {
        next = sound;
        notifyAll();
    }

    /** Silences playback and releases the audio device. */
    synchronized void close() {
        closed = true;
        notifyAll();
    }

    static AudioInputStream load(String sound) throws IOException, UnsupportedAudioFileException {
        var input = LouSound.class.getResourceAsStream(sound);
        if (input == null) throw new IOException(sound + " is missing");
        return AudioSystem.getAudioInputStream(new BufferedInputStream(input));
    }

    private void run() {
        try (AudioInputStream typing = load(TYPING); AudioInputStream finish = load(FINISH)) {
            // Both files share one format, which a test checks.
            AudioFormat format = typing.getFormat();
            byte[] typingBytes = typing.readAllBytes();
            byte[] finishBytes = finish.readAllBytes();
            int chunk = (int) (format.getFrameRate() * CHUNK_MILLIS / 1000) * format.getFrameSize();
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format, 3 * chunk);
                line.start();
                for (String sound = await(); sound != null; sound = await()) {
                    byte[] bytes = sound.equals(TYPING) ? typingBytes : finishBytes;
                    for (int at = 0; at < bytes.length && !interrupted(); at += chunk) {
                        line.write(bytes, at, Math.min(chunk, bytes.length - at));
                    }
                }
                line.stop();
                line.flush();
            }
        } catch (LineUnavailableException | IllegalArgumentException | IOException | UnsupportedAudioFileException
                | InterruptedException e) {
            // Sound is optional: Lou and the password still work without it.
        }
    }

    /** The next sound to play, or null once closed. */
    private synchronized String await() throws InterruptedException {
        while (next == null && !closed) wait();
        String sound = closed ? null : next;
        next = null;
        return sound;
    }

    private synchronized boolean interrupted() {
        return closed || next != null;
    }
}
