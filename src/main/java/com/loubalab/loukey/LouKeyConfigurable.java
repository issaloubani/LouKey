package com.loubalab.loukey;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Settings | Tools | LouKey. */
public final class LouKeyConfigurable implements Configurable {
    private OptionsPanel options;

    @Override
    public String getDisplayName() {
        return "LouKey";
    }

    @Override
    public JComponent createComponent() {
        options = new OptionsPanel(FlowLayout.LEFT);
        JPanel page = new JPanel(new BorderLayout());
        page.add(options, BorderLayout.NORTH);
        return page;
    }

    @Override
    public boolean isModified() {
        return !options.get().equals(PasswordConfig.load());
    }

    @Override
    public void apply() throws ConfigurationException {
        PasswordConfig config = options.get();
        if (config.groups().isEmpty()) throw new ConfigurationException("Select at least one character group.");
        config.save();
    }

    @Override
    public void reset() {
        options.set(PasswordConfig.load());
    }

    @Override
    public void disposeUIResources() {
        options = null;
    }
}
