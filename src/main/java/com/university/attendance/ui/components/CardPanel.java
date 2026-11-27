package com.university.attendance.ui.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.university.attendance.util.Theme;

public class CardPanel extends Div {
    public CardPanel(String title, Component... content) {
        addClassNames(LumoUtility.BorderRadius.LARGE, LumoUtility.Padding.LARGE,
                LumoUtility.Display.FLEX, LumoUtility.FlexDirection.COLUMN, LumoUtility.Gap.MEDIUM);
        getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        getStyle().set("box-shadow", Theme.cardShadow(UI.getCurrent()));
        getStyle().set("padding", Theme.SPACE_3);
        getStyle().set("border-radius", Theme.RADIUS_CARD);
        Span heading = new Span(title);
        heading.getStyle().set("font", Theme.CARD_TITLE);
        heading.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.TEXT));
        add(heading);
        add(content);
        setWidthFull();
    }
}
