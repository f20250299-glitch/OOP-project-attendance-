package com.university.attendance.ui.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Paragraph;

public class ConfirmDialog extends Dialog {
    public ConfirmDialog(String title, String message, Runnable onConfirm) {
        setHeaderTitle(title);
        add(new Paragraph(message));
        Button cancel = new Button("Cancel", event -> close());
        Button confirm = new Button("Confirm", event -> {
            onConfirm.run();
            close();
        });
        confirm.addClassName("primary");
        getFooter().add(cancel, confirm);
    }
}
