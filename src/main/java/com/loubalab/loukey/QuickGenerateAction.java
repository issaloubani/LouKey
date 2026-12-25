package com.loubalab.loukey;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Caret;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorModificationUtil;
import com.intellij.openapi.editor.ScrollType;
import com.intellij.openapi.project.DumbAwareAction;

/** Types a password at the caret. A right-click moves the caret to the mouse first. */
public final class QuickGenerateAction extends DumbAwareAction {
    @Override
    public ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void update(AnActionEvent event) {
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        event.getPresentation().setEnabledAndVisible(editor != null && !editor.isViewer());
    }

    @Override
    public void actionPerformed(AnActionEvent event) {
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        if (editor == null || !EditorModificationUtil.requestWriting(editor)) return;

        PasswordConfig config = PasswordConfig.load();
        editor.getCaretModel().removeSecondaryCarets();
        Caret caret = editor.getCaretModel().getPrimaryCaret();
        int start = caret.getSelectionStart();
        // Inserted in one step, so one undo removes it. The overlay only makes it look typed.
        WriteCommandAction.runWriteCommandAction(event.getProject(), "LouKey Quick Generate", null, () -> {
            editor.getDocument().replaceString(start, caret.getSelectionEnd(), config.generate());
            caret.removeSelection();
            caret.moveToOffset(start + config.length());
        });
        editor.getScrollingModel().scrollToCaret(ScrollType.MAKE_VISIBLE);
        MagicOverlay.show(editor, start, config.length());
    }
}
