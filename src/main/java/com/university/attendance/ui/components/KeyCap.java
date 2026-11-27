package com.university.attendance.ui.components;

import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Span;

public class KeyCap extends Span {
    public KeyCap(String key) {
        setText(key);
        getStyle().set("display", "inline-flex");
        getStyle().set("align-items", "center");
        getStyle().set("justify-content", "center");
        getStyle().set("min-width", "28px");
        getStyle().set("height", "28px");
        getStyle().set("padding", "0 " + Theme.SPACE_1);
        getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        getStyle().set("border-bottom-width", "2px");
        getStyle().set("border-radius", Theme.RADIUS_CONTROL);
        getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.TEXT));
        getStyle().set("font", Theme.CAPTION);
        getStyle().set("font-weight", "600");
    }
}
