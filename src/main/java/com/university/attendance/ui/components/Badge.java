package com.university.attendance.ui.components;

import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Span;

public class Badge extends Span {
    public enum Tone { PRIMARY, SAFE, WARNING, DANGER, INFO, MUTED }

    public Badge(String text, Tone tone) {
        setText(text);
        Theme.Color color = switch (tone) {
            case PRIMARY -> Theme.Color.PRIMARY;
            case SAFE -> Theme.Color.SAFE;
            case WARNING -> Theme.Color.WARNING;
            case DANGER -> Theme.Color.DANGER;
            case INFO -> Theme.Color.EXCUSED;
            case MUTED -> Theme.Color.MUTED;
        };
        getStyle().set("background", Theme.color(UI.getCurrent(), color) + "22");
        getStyle().set("color", Theme.color(UI.getCurrent(), color));
        getStyle().set("border-radius", "999px");
        getStyle().set("padding", Theme.SPACE_1 + " " + Theme.SPACE_2);
        getStyle().set("font", Theme.CAPTION);
        getStyle().set("font-weight", "600");
    }
}
