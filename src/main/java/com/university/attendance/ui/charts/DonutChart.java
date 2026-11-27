package com.university.attendance.ui.charts;

import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class DonutChart extends ChartHtml {
    public DonutChart(Map<AttendanceStatus, Integer> counts) {
        super(svg(counts));
        getElement().setAttribute("role", "img");
        getElement().setAttribute("aria-label", "Attendance status donut chart");
    }

    private static String svg(Map<AttendanceStatus, Integer> counts) {
        Map<AttendanceStatus, Integer> data = new LinkedHashMap<>(counts);
        int total = data.values().stream().mapToInt(Integer::intValue).sum();
        String text = Theme.color(UI.getCurrent(), Theme.Color.TEXT);
        String muted = Theme.color(UI.getCurrent(), Theme.Color.MUTED);
        StringBuilder out = new StringBuilder();
        out.append("<svg width='100%' height='260' viewBox='0 0 420 260' xmlns='http://www.w3.org/2000/svg'>");
        out.append("<g transform='translate(10,0)'>");
        out.append("<circle cx='110' cy='130' r='82' fill='none' stroke='")
                .append(Theme.color(UI.getCurrent(), Theme.Color.BORDER)).append("' stroke-width='26'/>");
        if (total == 0) {
            out.append("<circle cx='110' cy='130' r='82' fill='none' stroke='")
                    .append(Theme.color(UI.getCurrent(), Theme.Color.MUTED))
                    .append("' stroke-width='26' stroke-dasharray='1 515'/>");
        } else {
            double angle = -90;
            for (Map.Entry<AttendanceStatus, Integer> entry : data.entrySet()) {
                int value = entry.getValue();
                if (value <= 0) {
                    continue;
                }
                double sweep = value * 360.0 / total;
                double end = angle + Math.min(sweep, 359.9);
                String color = Theme.color(UI.getCurrent(), colorFor(entry.getKey()));
                out.append("<path d='").append(arc(110, 130, 82, angle, end)).append("' fill='none' stroke='")
                        .append(color).append("' stroke-width='26' stroke-linecap='butt'>")
                        .append("<title>").append(entry.getKey().displayName()).append(": ").append(value)
                        .append(" (").append(String.format(Locale.US, "%.1f%%", value * 100.0 / total))
                        .append(")</title>")
                        .append("<animate attributeName='opacity' from='0' to='1' dur='0.4s' fill='freeze'/>")
                        .append("</path>");
                angle = end;
            }
        }
        out.append("<text x='110' y='126' text-anchor='middle' font-size='26' font-weight='600' fill='")
                .append(text).append("'>").append(total).append("</text>");
        out.append("<text x='110' y='148' text-anchor='middle' font-size='12' fill='")
                .append(muted).append("'>sessions</text></g>");

        int legendY = 62;
        for (Map.Entry<AttendanceStatus, Integer> entry : data.entrySet()) {
            String color = Theme.color(UI.getCurrent(), colorFor(entry.getKey()));
            out.append("<rect x='250' y='").append(legendY - 10).append("' width='12' height='12' rx='6' fill='")
                    .append(color).append("'/>");
            out.append("<text x='270' y='").append(legendY).append("' font-size='13' fill='")
                    .append(text).append("'>").append(entry.getKey().displayName()).append("</text>");
            out.append("<text x='400' y='").append(legendY).append("' text-anchor='end' font-size='13' fill='")
                    .append(muted).append("'>").append(entry.getValue()).append("</text>");
            legendY += 34;
        }
        out.append("</svg>");
        return out.toString();
    }

    private static Theme.Color colorFor(AttendanceStatus status) {
        return switch (status) {
            case PRESENT -> Theme.Color.SAFE;
            case LATE -> Theme.Color.WARNING;
            case ABSENT -> Theme.Color.DANGER;
            case EXCUSED -> Theme.Color.EXCUSED;
        };
    }

    private static String arc(double cx, double cy, double radius, double start, double end) {
        double startX = cx + radius * Math.cos(Math.toRadians(start));
        double startY = cy + radius * Math.sin(Math.toRadians(start));
        double endX = cx + radius * Math.cos(Math.toRadians(end));
        double endY = cy + radius * Math.sin(Math.toRadians(end));
        int large = end - start > 180 ? 1 : 0;
        return String.format(Locale.US, "M %.2f %.2f A %.2f %.2f 0 %d 1 %.2f %.2f",
                startX, startY, radius, radius, large, endX, endY);
    }
}
