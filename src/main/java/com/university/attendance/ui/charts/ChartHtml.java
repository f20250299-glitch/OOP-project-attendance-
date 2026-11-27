package com.university.attendance.ui.charts;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.function.SerializableSupplier;
import org.jsoup.safety.Safelist;

public class ChartHtml extends Html {
    private static final SerializableSupplier<Safelist> SAFELIST = ChartHtml::safelist;

    public ChartHtml(String svg) {
        super(svg, SAFELIST);
        getElement().setAttribute("class", "attendance-chart");
    }

    private static Safelist safelist() {
        return Safelist.none()
                .addTags("svg", "g", "circle", "rect", "line", "path", "text", "title", "animate")
                .addAttributes("*", "width", "height", "viewBox", "xmlns", "fill", "stroke",
                        "stroke-width", "stroke-dasharray", "stroke-dashoffset", "stroke-linecap",
                        "stroke-linejoin", "rx", "cx", "cy", "r", "x", "y", "x1", "x2", "y1", "y2",
                        "d", "transform", "font-size", "font-family", "font-weight", "text-anchor",
                        "opacity", "role", "aria-label", "from", "to", "dur")
                .addProtocols("svg", "xmlns", "http", "https");
    }
}
