package com.loubalab.loukey;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Settings | Tools | LouKey. */
public final class LouKeyConfigurable implements Configurable {
    private static final String SOUND_KEY = "com.loubalab.loukey.sound";

    private OptionsPanel options;
    private JCheckBox sound;

    static boolean soundEnabled() {
        return PropertiesComponent.getInstance().getBoolean(SOUND_KEY, true);
    }

    @Override
    public String getDisplayName() {
        return "LouKey";
    }

    @Override
    public JComponent createComponent() {
        options = new OptionsPanel(FlowLayout.LEFT);
        sound = new JCheckBox("Play sounds");
        JPanel soundRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        soundRow.add(sound);
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 6));
        rows.add(options);
        rows.add(soundRow);
        JPanel page = new JPanel(new BorderLayout());
        page.add(rows, BorderLayout.NORTH);
        return page;
    }

    @Override
    public boolean isModified() {
        return !options.get().equals(PasswordConfig.load()) || sound.isSelected() != soundEnabled();
    }

    @Override
    public void apply() throws ConfigurationException {
        PasswordConfig config = options.get();
        if (config.groups().isEmpty()) throw new ConfigurationException("Select at least one character group.");
        config.save();
        PropertiesComponent.getInstance().setValue(SOUND_KEY, sound.isSelected(), true);
    }

    @Override
    public void reset() {
        options.set(PasswordConfig.load());
        sound.setSelected(soundEnabled());
    }

    @Override
    public void disposeUIResources() {
        options = null;
        sound = null;
    }
}
