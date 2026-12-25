package com.loubalab.loukey;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.RangeMarker;
import com.intellij.openapi.editor.colors.EditorColors;
import com.intellij.openapi.editor.colors.EditorFontType;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Lou hovers over the end of the inserted text while scrambled characters turn into the inserted text. Mouse events pass through. */
final class MagicOverlay extends JComponent {
    private static final int GAP = 4;
    private static final int SPARK_REACH = 14;
    private static final String GLYPHS = "#@*+=%&?$!";
    private static final Color[] SPARKS = {new Color(0xFF6B7A), new Color(0x2BB89A), new Color(0xF2992E), new Color(0xA98BE0)};

    private final Editor editor;
    private final RangeMarker text;
    private final int length;
    private final LouAnimation lou = new LouAnimation(2, LouKeyConfigurable.soundEnabled());
    /** Decoration only. It never touches the password. */
    private final Random random = new Random();
    private final long startedAt = System.nanoTime();
    private final Timer timer = new Timer(40, event -> tick());

    private MagicOverlay(Editor editor, int start, int length) {
        this.editor = editor;
        this.length = length;
        text = editor.getDocument().createRangeMarker(start, start + length);
        setLayout(null);
        add(lou);
    }

    static void show(Editor editor, int start, int length) {
        JRootPane root = SwingUtilities.getRootPane(editor.getContentComponent());
        if (root == null) return;
        MagicOverlay overlay = new MagicOverlay(editor, start, length);
        root.getLayeredPane().add(overlay, JLayeredPane.DRAG_LAYER);
        overlay.lou.play(length);
        overlay.timer.start();
        overlay.tick();
    }

    private void tick() {
        JComponent content = editor.getContentComponent();
        if (editor.isDisposed() || !text.isValid() || !content.isShowing() || !lou.isPlaying()
                || SwingUtilities.getRootPane(content) != SwingUtilities.getRootPane(this)) {
            close();
            return;
        }
        setBounds(0, 0, getParent().getWidth(), getParent().getHeight());
        ApplicationManager.getApplication().runReadAction(() -> {
            Point first = locate(text.getStartOffset());
            Point last = locate(text.getEndOffset());
            int lineHeight = editor.getLineHeight();
            int width = lou.getPreferredSize().width;
            int height = lou.getPreferredSize().height;
            int x = Math.max(0, Math.min(last.x - width / 2, getWidth() - width));
            int above = first.y - height - GAP;
            lou.setBounds(x, above >= 0 ? above : last.y + lineHeight + GAP, width, height);
            repaint(0, first.y - SPARK_REACH, getWidth(), last.y - first.y + lineHeight + 2 * SPARK_REACH);
        });
    }

    private void close() {
        timer.stop();
        lou.stop();
        text.dispose();
        var parent = getParent();
        if (parent != null) {
            parent.remove(this);
            parent.repaint();
        }
    }

    private Point locate(int offset) {
        return SwingUtilities.convertPoint(editor.getContentComponent(), editor.offsetToXY(offset), this);
    }

    @Override
    public boolean contains(int x, int y) {
        return false;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (editor.isDisposed() || !text.isValid()) return;
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            JComponent content = editor.getContentComponent();
            Rectangle visible = SwingUtilities.convertRectangle(content, content.getVisibleRect(), this);
            g.clipRect(visible.x, visible.y, visible.width, visible.height);
            ApplicationManager.getApplication().runReadAction(() -> paintMagic(g));
        } finally {
            g.dispose();
        }
    }

    private void paintMagic(Graphics2D g) {
        double typed = LouAnimation.typedFraction(length, (System.nanoTime() - startedAt) / 1_000_000);
        if (typed >= 1) return;

        var scheme = editor.getColorsScheme();
        Color caretRow = scheme.getColor(EditorColors.CARET_ROW_COLOR);
        g.setFont(scheme.getFont(EditorFontType.PLAIN));
        int ascent = editor.getAscent();
        int lineHeight = editor.getLineHeight();
        int edge = text.getStartOffset() + (int) (typed * length);
        for (int offset = edge; offset < text.getEndOffset(); offset++) {
            Point at = locate(offset);
            Point next = locate(offset + 1);
            int width = next.y == at.y ? next.x - at.x : g.getFontMetrics().charWidth('#');
            g.setColor(editor.getContentComponent().getBackground());
            g.fillRect(at.x, at.y, width, lineHeight);
            if (caretRow != null) {
                g.setColor(caretRow);
                g.fillRect(at.x, at.y, width, lineHeight);
            }
            g.setColor(SPARKS[random.nextInt(SPARKS.length)]);
            g.drawString(String.valueOf(GLYPHS.charAt(random.nextInt(GLYPHS.length()))), at.x, at.y + ascent);
        }

        Point tip = locate(edge);
        for (Color color : SPARKS) {
            int x = tip.x + random.nextInt(2 * SPARK_REACH) - SPARK_REACH;
            int y = tip.y + random.nextInt(lineHeight + SPARK_REACH) - SPARK_REACH / 2;
            g.setColor(color);
            g.fillRect(x - 2, y, 6, 2);
            g.fillRect(x, y - 2, 2, 6);
        }
    }
}
