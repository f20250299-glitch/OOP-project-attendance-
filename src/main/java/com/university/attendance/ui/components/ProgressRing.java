package com.university.attendance.ui.components;

import com.university.attendance.ui.charts.ChartHtml;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;

import java.util.Locale;

public class ProgressRing extends ChartHtml {
    public ProgressRing(double percentage, Theme.Color tone) {
        super(svg(percentage, tone));
        getElement().setAttribute("role", "img");
        getElement().setAttribute("aria-label", String.format(Locale.US, "%.1f%%", percentage));
    }

    private static String svg(double percentage, Theme.Color tone) {
        double value = Math.max(0, Math.min(100, percentage));
        double circumference = 2 * Math.PI * 48;
        double offset = circumference * (1 - value / 100.0);
        String stroke = Theme.color(UI.getCurrent(), tone);
        String track = Theme.color(UI.getCurrent(), Theme.Color.BORDER);
        String text = Theme.color(UI.getCurrent(), Theme.Color.TEXT);
        return String.format(Locale.US, """
                <svg width="118" height="118" viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg">
                  <circle cx="60" cy="60" r="48" fill="none" stroke="%s" stroke-width="10"/>
                  <circle cx="60" cy="60" r="48" fill="none" stroke="%s" stroke-width="10"
                          stroke-linecap="round" stroke-dasharray="%.2f" stroke-dashoffset="%.2f"
                          transform="rotate(-90 60 60)">
                    <animate attributeName="stroke-dashoffset" from="%.2f" to="%.2f" dur="0.45s" fill="freeze"/>
                  </circle>
                  <text x="60" y="66" text-anchor="middle" font-family="%s" font-size="20"
                        font-weight="600" fill="%s">%.1f%%</text>
                </svg>
                """, track, stroke, circumference, offset, circumference, offset,
                Theme.FONT_STACK.replace("'", ""), text, value);
    }
}
