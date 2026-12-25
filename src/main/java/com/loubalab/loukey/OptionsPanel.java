package com.loubalab.loukey;

import com.loubalab.loukey.PasswordGenerator.Group;
import java.awt.FlowLayout;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/** Length and character groups, shared by the popup and the settings page. */
final class OptionsPanel extends JPanel {
    final JSpinner length = new JSpinner(new SpinnerNumberModel(
            PasswordGenerator.DEFAULT_LENGTH, PasswordGenerator.MIN_LENGTH, PasswordGenerator.MAX_LENGTH, 1));
    final Map<Group, JCheckBox> groups = new EnumMap<>(Group.class);

    OptionsPanel(int alignment) {
        super(new FlowLayout(alignment, 6, 0));
        JLabel lengthLabel = new JLabel("Length");
        lengthLabel.setLabelFor(length);
        add(lengthLabel);
        add(length);
        for (Group group : Group.values()) {
            JCheckBox box = new JCheckBox(group.label, true);
            box.getAccessibleContext().setAccessibleName("Include " + group.name().toLowerCase());
            groups.put(group, box);
            add(box);
        }
    }

    PasswordConfig get() {
        Set<Group> selected = EnumSet.noneOf(Group.class);
        groups.forEach((group, box) -> {
            if (box.isSelected()) selected.add(group);
        });
        return new PasswordConfig((Integer) length.getValue(), selected);
    }

    void set(PasswordConfig config) {
        length.setValue(config.length());
        groups.forEach((group, box) -> box.setSelected(config.groups().contains(group)));
    }
}
