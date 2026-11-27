package com.university.attendance.ui.components;

import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class StatCard extends Div {
    public StatCard(VaadinIcon icon, String value, String label, String trend, Theme.Color tone) {
        addClassNames(LumoUtility.BorderRadius.LARGE, LumoUtility.Padding.LARGE,
                LumoUtility.Display.FLEX, LumoUtility.Gap.MEDIUM);
        getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        getStyle().set("box-shadow", Theme.cardShadow(UI.getCurrent()));
        getStyle().set("border-radius", Theme.RADIUS_CARD);
        getStyle().set("padding", Theme.SPACE_3);
        getStyle().set("align-items", "center");

        Icon glyph = icon.create();
        glyph.setColor(Theme.color(UI.getCurrent(), tone));
        glyph.getStyle().set("background", Theme.color(UI.getCurrent(), tone) + "22");
        glyph.getStyle().set("border-radius", Theme.RADIUS_CONTROL);
        glyph.getStyle().set("padding", Theme.SPACE_1);

        Div text = new Div();
        Span number = new Span(value);
        number.getStyle().set("font", "600 24px/1.2 " + Theme.FONT_STACK);
        number.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.TEXT));
        Span caption = new Span(label);
        caption.getStyle().set("font", Theme.CAPTION);
        caption.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        Span delta = new Span(trend);
        delta.getStyle().set("font", Theme.CAPTION);
        delta.getStyle().set("color", Theme.color(UI.getCurrent(), tone));
        text.add(number, caption, delta);
        add(glyph, text);
        setWidthFull();
    }
}
