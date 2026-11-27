package com.university.attendance.ui.components;

import com.university.attendance.util.Theme;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class FilterBar extends HorizontalLayout {
    private final TextField search = new TextField("Search");

    public FilterBar(Component... filters) {
        addClassNames(LumoUtility.Display.FLEX, LumoUtility.AlignItems.END, LumoUtility.Gap.MEDIUM);
        setWidthFull();
        getStyle().set("padding", Theme.SPACE_2 + " 0");
        search.setPlaceholder("Type to filter...");
        search.setClearButtonVisible(true);
        search.setWidth("260px");
        add(search);
        add(filters);
    }

    public String searchText() {
        return search.getValue() == null ? "" : search.getValue().trim().toLowerCase();
    }

    public void onSearch(
            HasValue.ValueChangeListener<AbstractField.ComponentValueChangeEvent<TextField, String>> listener) {
        search.addValueChangeListener(listener);
    }
}
