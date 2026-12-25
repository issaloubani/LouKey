package com.loubalab.loukey;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/** Plain Swing on purpose: the IDE look and feel themes it, and it can be tested without the IDE. */
final class LouKeyPanel extends JPanel {
    final LouAnimation lou;
    final JPasswordField password = new JPasswordField(24);
    final JCheckBox reveal = new JCheckBox("Reveal");
    final OptionsPanel options = new OptionsPanel(FlowLayout.CENTER);
    final JButton generate = new JButton("Generate");
    final JButton copy = new JButton("Copy");

    LouKeyPanel(PasswordConfig config, boolean soundEnabled) {
        super(new BorderLayout(0, 8));
        lou = new LouAnimation(3, soundEnabled);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        password.setEditable(false);
        password.setFont(new Font(Font.MONOSPACED, Font.PLAIN, password.getFont().getSize()));
        password.getAccessibleContext().setAccessibleName("Generated password");
        char mask = password.getEchoChar();
        reveal.addActionListener(event -> password.setEchoChar(reveal.isSelected() ? 0 : mask));

        options.set(config);
        options.groups.values().forEach(box ->
                box.addActionListener(event -> generate.setEnabled(!options.get().groups().isEmpty())));

        JPanel output = new JPanel(new BorderLayout(6, 0));
        output.add(password, BorderLayout.CENTER);
        output.add(reveal, BorderLayout.EAST);

        generate.addActionListener(event -> generatePassword());
        copy.addActionListener(event -> copyPassword());
        copy.setEnabled(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        buttons.add(generate);
        buttons.add(copy);

        JPanel controls = new JPanel(new GridLayout(0, 1, 0, 6));
        controls.add(options);
        controls.add(output);
        controls.add(buttons);
        add(lou, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
    }

    /** Called when the popup closes. */
    void clear() {
        lou.stop();
        password.setText("");
        copy.setEnabled(false);
    }

    private void generatePassword() {
        PasswordConfig config = options.get();
        password.setText(config.generate());
        password.setCaretPosition(0);
        copy.setText("Copy");
        copy.setEnabled(true);
        lou.play(config.length());
    }

    private void copyPassword() {
        try {
            // Not CopyPasteManager: that would also add the password to the IDE's paste history.
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(new String(password.getPassword())), null);
            copy.setText("Copied");
        } catch (IllegalStateException clipboardBusy) {
            copy.setText("Clipboard busy, retry");
        }
    }
}
