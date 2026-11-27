package com.university.attendance.ui.components;

import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;

public class EmptyState extends Div {
    public EmptyState(VaadinIcon icon, String message, String actionText, Runnable action) {
        getStyle().set("display", "flex");
        getStyle().set("flex-direction", "column");
        getStyle().set("align-items", "center");
        getStyle().set("gap", Theme.SPACE_2);
        getStyle().set("padding", Theme.SPACE_4);
        Icon glyph = icon.create();
        glyph.setColor(Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        glyph.setSize("32px");
        Span text = new Span(message);
        text.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        text.getStyle().set("font", Theme.BODY);
        add(glyph, text);
        if (action != null && actionText != null) {
            Button button = new Button(actionText, event -> action.run());
            button.addClassName("primary");
            add(button);
        }
    }
}
