package com.university.attendance.ui.charts;

import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BarChart extends ChartHtml {
    public BarChart(Map<String, Double> data) {
        super(svg(data));
        getElement().setAttribute("role", "img");
        getElement().setAttribute("aria-label", "Bar chart");
    }

    private static String svg(Map<String, Double> data) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(data.entrySet());
        double max = Math.max(1.0, entries.stream().mapToDouble(Map.Entry::getValue).max().orElse(1.0));
        String primary = Theme.color(UI.getCurrent(), Theme.Color.PRIMARY);
        String border = Theme.color(UI.getCurrent(), Theme.Color.BORDER);
        String muted = Theme.color(UI.getCurrent(), Theme.Color.MUTED);
        StringBuilder out = new StringBuilder();
        out.append("<svg width='100%' height='260' viewBox='0 0 560 260' xmlns='http://www.w3.org/2000/svg'>");
        for (int i = 0; i <= 2; i++) {
            int y = 30 + i * 60;
            out.append("<line x1='50' y1='").append(y).append("' x2='540' y2='").append(y)
                    .append("' stroke='").append(border).append("' stroke-dasharray='4 6'/>");
        }
        if (entries.isEmpty()) {
            out.append("<text x='295' y='140' text-anchor='middle' font-size='14' fill='")
                    .append(muted).append("'>No data</text>");
            out.append("</svg>");
            return out.toString();
        }
        int count = entries.size();
        double slot = 480.0 / count;
        double barWidth = Math.min(46, slot * 0.55);
        for (int i = 0; i < count; i++) {
            Map.Entry<String, Double> entry = entries.get(i);
            double value = entry.getValue();
            double height = Math.max(2, value / max * 160);
            double x = 60 + i * slot + (slot - barWidth) / 2;
            double y = 190 - height;
            out.append("<rect x='").append(x).append("' y='").append(y).append("' width='")
                    .append(barWidth).append("' height='").append(height).append("' rx='8' fill='")
                    .append(primary).append("'>")
                    .append("<title>").append(escape(entry.getKey())).append(": ")
                    .append(String.format(Locale.US, "%.1f", value)).append("</title>")
                    .append("<animate attributeName='height' from='0' to='").append(height)
                    .append("' dur='0.45s' fill='freeze'/>")
                    .append("<animate attributeName='y' from='190' to='").append(y)
                    .append("' dur='0.45s' fill='freeze'/>")
                    .append("</rect>");
            out.append("<text x='").append(x + barWidth / 2).append("' y='215' text-anchor='middle' font-size='11' fill='")
                    .append(muted).append("'>").append(escape(abbreviate(entry.getKey()))).append("</text>");
        }
        out.append("</svg>");
        return out.toString();
    }

    private static String abbreviate(String value) {
        return value.length() > 9 ? value.substring(0, 8) + "…" : value;
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
