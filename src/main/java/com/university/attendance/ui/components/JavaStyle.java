package com.university.attendance.ui.components;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.function.SerializableSupplier;
import org.jsoup.safety.Safelist;

public class JavaStyle extends Html {
    private static final SerializableSupplier<Safelist> SAFELIST = () -> Safelist.none().addTags("style");

    public JavaStyle(String css) {
        super("<style>" + css + "</style>", SAFELIST);
    }
}
