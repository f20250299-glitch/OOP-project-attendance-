package com.university.attendance.ui.views;

import com.university.attendance.ui.components.CardPanel;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;

import java.util.Locale;

final class ViewSupport {
    private ViewSupport() {
    }

    static Div page(String title, String description, Component... sections) {
        Div wrapper = new Div();
        wrapper.getStyle().set("padding", Theme.SPACE_3);
        wrapper.getStyle().set("display", "flex");
        wrapper.getStyle().set("flex-direction", "column");
        wrapper.getStyle().set("gap", Theme.SPACE_3);
        wrapper.getStyle().set("width", "100%");
        wrapper.getStyle().set("box-sizing", "border-box");
        H2 heading = new H2(title);
        heading.getStyle().set("font", Theme.PAGE_TITLE);
        heading.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.TEXT));
        heading.getStyle().set("margin", "0");
        Span note = new Span(description);
        note.getStyle().set("font", Theme.BODY);
        note.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        wrapper.add(heading, note);
        wrapper.add(sections);
        return wrapper;
    }

    static CardPanel section(String title, Component... content) {
        return new CardPanel(title, content);
    }

    static <T> Grid<T> grid(Grid<T> grid) {
        grid.setWidthFull();
        grid.getStyle().set("border-radius", Theme.RADIUS_CARD);
        grid.getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        return grid;
    }

    static String percent(double value) {
        return String.format(Locale.US, "%.1f%%", value);
    }

    static String statusLabel(String value) {
        return value.charAt(0) + value.substring(1).toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
