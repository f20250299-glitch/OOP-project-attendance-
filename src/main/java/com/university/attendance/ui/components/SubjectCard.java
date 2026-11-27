package com.university.attendance.ui.components;

import com.university.attendance.model.HealthStatus;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

public class SubjectCard extends Div {
    public SubjectCard(String courseName, double percentage, int attended, int total,
                       HealthStatus health, String actionText) {
        addClassNames("subject-card");
        getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        getStyle().set("border-radius", Theme.RADIUS_CARD);
        getStyle().set("box-shadow", Theme.cardShadow(UI.getCurrent()));
        getStyle().set("padding", Theme.SPACE_3);
        getStyle().set("display", "flex");
        getStyle().set("gap", Theme.SPACE_2);
        getStyle().set("align-items", "center");
        getStyle().set("cursor", "pointer");
        getStyle().set("transition", "transform 180ms ease, box-shadow 180ms ease");
        getElement().addEventListener("mouseenter", event -> getStyle().set("transform", "translateY(-2px)"));
        getElement().addEventListener("mouseleave", event -> getStyle().set("transform", "none"));
        getElement().addEventListener("keydown", event -> fireEvent(new ClickEvent<>(this)))
                .setFilter("event.key === 'Enter' || event.key === ' '");
        getElement().setAttribute("tabindex", "0");
        getElement().setAttribute("role", "button");

        Theme.Color tone = switch (health) {
            case SAFE -> Theme.Color.SAFE;
            case AT_RISK -> Theme.Color.WARNING;
            case LOW -> Theme.Color.DANGER;
        };
        Div body = new Div();
        Span name = new Span(courseName);
        name.getStyle().set("font", Theme.CARD_TITLE);
        name.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.TEXT));
        Span counts = new Span(attended + " / " + total + " classes");
        counts.getStyle().set("font", Theme.BODY);
        counts.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        Badge status = new Badge(health.name().replace('_', ' '), Badge.Tone.valueOf(tone.name()));
        Badge action = new Badge(actionText, Badge.Tone.PRIMARY);
        body.add(name, counts, status, action);
        body.getStyle().set("display", "flex");
        body.getStyle().set("flex-direction", "column");
        body.getStyle().set("gap", Theme.SPACE_1);
        add(new ProgressRing(percentage, tone), body);
    }

    public void onClick(ComponentEventListener<ClickEvent<Div>> listener) {
        addClickListener(listener);
    }
}
