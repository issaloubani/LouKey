package com.loubalab.loukey;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.ui.popup.JBPopup;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.util.Disposer;

public final class LouKeyAction extends DumbAwareAction {
    @Override
    public void actionPerformed(AnActionEvent event) {
        LouKeyPanel panel = new LouKeyPanel(PasswordConfig.load(), LouKeyConfigurable.soundEnabled());
        JBPopup popup = JBPopupFactory.getInstance()
                .createComponentPopupBuilder(panel, panel.generate)
                .setTitle("LouKey")
                .setMovable(true)
                .setFocusable(true)
                .setRequestFocus(true)
                .createPopup();
        Disposer.register(popup, panel::clear);
        popup.showInFocusCenter();
    }
}
