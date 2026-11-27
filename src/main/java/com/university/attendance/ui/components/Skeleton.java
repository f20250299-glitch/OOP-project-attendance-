package com.university.attendance.ui.components;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.progressbar.ProgressBar;

public class Skeleton extends Div {
    public Skeleton() {
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setWidthFull();
        add(bar);
    }
}
