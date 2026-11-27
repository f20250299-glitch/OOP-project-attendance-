package com.university.attendance.ui.charts;

import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LineChart extends ChartHtml {
    public LineChart(Map<LocalDate, Double> values) {
        super(svg(values));
        getElement().setAttribute("role", "img");
        getElement().setAttribute("aria-label", "Attendance trend line chart");
    }

    private record Point(double x, double y, double value, String label) {
    }

    private static String svg(Map<LocalDate, Double> values) {
        List<Map.Entry<LocalDate, Double>> sorted = new ArrayList<>(values.entrySet());
        sorted.sort(Comparator.comparing(Map.Entry::getKey));
        String primary = Theme.color(UI.getCurrent(), Theme.Color.PRIMARY);
        String border = Theme.color(UI.getCurrent(), Theme.Color.BORDER);
        String muted = Theme.color(UI.getCurrent(), Theme.Color.MUTED);
        StringBuilder out = new StringBuilder();
        out.append("<svg width='100%' height='260' viewBox='0 0 560 260' xmlns='http://www.w3.org/2000/svg'>");

        for (int i = 0; i <= 4; i++) {
            int y = 30 + i * 40;
            out.append("<line x1='50' y1='").append(y).append("' x2='540' y2='").append(y)
                    .append("' stroke='").append(border).append("' stroke-dasharray='4 6'/>");
            out.append("<text x='42' y='").append(y + 4).append("' text-anchor='end' font-size='10' fill='")
                    .append(muted).append("'>").append(100 - i * 25).append("</text>");
        }

        if (sorted.isEmpty()) {
            out.append("<text x='280' y='120' text-anchor='middle' font-size='13' fill='")
                    .append(muted).append("'>No trend data yet</text></svg>");
            return out.toString();
        }

        List<Point> points = new ArrayList<>();
        int size = sorted.size();
        for (int i = 0; i < size; i++) {
            Map.Entry<LocalDate, Double> entry = sorted.get(i);
            double x = size == 1 ? 295 : 55 + i * (480.0 / (size - 1));
            double y = 190 - Math.max(0, Math.min(100, entry.getValue())) / 100.0 * 160;
            points.add(new Point(x, y, entry.getValue(), entry.getKey().toString()));
        }

        out.append("<path d='").append(smoothPath(points)).append("' fill='none' stroke='")
                .append(primary).append("' stroke-width='3' stroke-linecap='round' stroke-linejoin='round'>")
                .append("<animate attributeName='opacity' from='0' to='1' dur='0.45s' fill='freeze'/></path>");
        for (Point point : points) {
            out.append("<circle cx='").append(point.x).append("' cy='").append(point.y)
                    .append("' r='5' fill='").append(Theme.color(UI.getCurrent(), Theme.Color.CARD))
                    .append("' stroke='").append(primary).append("' stroke-width='3'>")
                    .append("<title>").append(point.label).append(": ")
                    .append(String.format(Locale.US, "%.1f%%", point.value)).append("</title></circle>");
        }
        out.append("<text x='55' y='220' font-size='11' fill='").append(muted).append("'>")
                .append(points.get(0).label).append("</text>");
        out.append("<text x='535' y='220' text-anchor='end' font-size='11' fill='").append(muted).append("'>")
                .append(points.get(points.size() - 1).label).append("</text>");
        out.append("</svg>");
        return out.toString();
    }

    private static String smoothPath(List<Point> points) {
        if (points.size() == 1) {
            Point point = points.get(0);
            return String.format(Locale.US, "M %.2f %.2f L %.2f %.2f", point.x, point.y,
                    point.x + 1, point.y);
        }
        StringBuilder path = new StringBuilder();
        path.append(String.format(Locale.US, "M %.2f %.2f", points.get(0).x, points.get(0).y));
        for (int i = 0; i < points.size() - 1; i++) {
            Point p0 = points.get(Math.max(0, i - 1));
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            Point p3 = points.get(Math.min(points.size() - 1, i + 2));
            double c1x = p1.x + (p2.x - p0.x) / 6.0;
            double c1y = p1.y + (p2.y - p0.y) / 6.0;
            double c2x = p2.x - (p3.x - p1.x) / 6.0;
            double c2y = p2.y - (p3.y - p1.y) / 6.0;
            path.append(String.format(Locale.US, " C %.2f %.2f %.2f %.2f %.2f %.2f",
                    c1x, c1y, c2x, c2y, p2.x, p2.y));
        }
        return path.toString();
    }
}
