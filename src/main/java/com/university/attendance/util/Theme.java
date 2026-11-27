package com.university.attendance.util;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.theme.lumo.Lumo;
import jakarta.servlet.http.Cookie;

/** Central design tokens and Lumo overrides for light and dark modes. */
public final class Theme {
    private static final String STORAGE_KEY = "attendance-theme";

    public static final String SPACE_1 = "8px";
    public static final String SPACE_2 = "16px";
    public static final String SPACE_3 = "24px";
    public static final String SPACE_4 = "32px";
    public static final String RADIUS_CARD = "12px";
    public static final String RADIUS_CONTROL = "8px";
    public static final String FONT_STACK = "Inter, 'Segoe UI', system-ui, sans-serif";
    public static final String PAGE_TITLE = "600 24px/1.3 " + FONT_STACK;
    public static final String CARD_TITLE = "600 16px/1.4 " + FONT_STACK;
    public static final String BODY = "400 14px/1.5 " + FONT_STACK;
    public static final String CAPTION = "400 12px/1.4 " + FONT_STACK;

    private static final Palette LIGHT = new Palette(
            "#F5F7FB", "#FFFFFF", "#4F46E5", "#4338CA", "#111827", "#6B7280", "#E5E7EB");
    private static final Palette DARK = new Palette(
            "#0F172A", "#1E293B", "#818CF8", "#818CF8", "#F1F5F9", "#94A3B8", "#334155");

    public static final String SAFE = "#10B981";
    public static final String WARNING = "#F59E0B";
    public static final String DANGER = "#EF4444";
    public static final String EXCUSED = "#3B82F6";

    private static final class DarkMode {
        private final boolean value;

        private DarkMode(boolean value) {
            this.value = value;
        }
    }

    private Theme() {
    }

    /** Semantic colour slots used by every component and chart. */
    public enum Color {
        BACKGROUND, CARD, PRIMARY, PRIMARY_HOVER, TEXT, MUTED, BORDER,
        SAFE, WARNING, DANGER, EXCUSED
    }

    private record Palette(String background, String card, String primary, String primaryHover,
                           String text, String muted, String border) {
    }

    /** Applies the selected palette to the whole UI. */
    public static void apply(UI ui, boolean dark) {
        Palette palette = dark ? DARK : LIGHT;
        ui.getElement().getThemeList().set(Lumo.DARK, dark);
        var style = ui.getElement().getStyle();
        style.set("--lumo-primary-color", palette.primary);
        style.set("--lumo-primary-color-50pct", palette.primaryHover);
        style.set("--lumo-primary-color-10pct", dark ? "#312E81" : "#EEF2FF");
        style.set("--lumo-primary-text-color", palette.primary);
        style.set("--lumo-base-color", palette.card);
        style.set("--lumo-background-color", palette.background);
        style.set("--lumo-surface", palette.card);
        style.set("--lumo-surface-bright", palette.card);
        style.set("--lumo-body-text-color", palette.text);
        style.set("--lumo-secondary-text-color", palette.muted);
        style.set("--lumo-border-color", palette.border);
        style.set("--lumo-font-family", FONT_STACK);
        style.set("--app-background", palette.background);
        style.set("--app-card", palette.card);
        style.set("background", palette.background);
        style.set("color", palette.text);
        ui.getSession().setAttribute(DarkMode.class, new DarkMode(dark));
    }

    /** Returns whether dark mode is active for the current UI. */
    public static boolean isDark(UI ui) {
        DarkMode mode = ui.getSession().getAttribute(DarkMode.class);
        return mode != null && mode.value;
    }

    /** Flips the active palette and stores the choice in browser storage. */
    public static void toggle(UI ui) {
        boolean dark = !isDark(ui);
        apply(ui, dark);
        remember(ui, dark);
    }

    /** Persists the current choice in a server-readable cookie and localStorage. */
    public static void remember(UI ui, boolean dark) {
        String value = dark ? "dark" : "light";
        storeCookie(value);
        ui.getElement().executeJs("localStorage.setItem($0, $1)", STORAGE_KEY, value);
    }

    /** Restores a previously chosen palette before views construct their styling. */
    public static void restore(UI ui) {
        String stored = cookieValue();
        if (stored == null) {
            apply(ui, isDark(ui));
            ui.getElement().executeJs("return localStorage.getItem($0)", STORAGE_KEY)
                    .then(String.class, value -> {
                        if (value != null && (value.equals("dark") || value.equals("light"))) {
                            apply(ui, value.equals("dark"));
                            storeCookie(value);
                        }
                    });
            return;
        }
        apply(ui, "dark".equals(stored));
    }

    private static String cookieValue() {
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (request == null) {
            return null;
        }
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (STORAGE_KEY.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private static void storeCookie(String value) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response == null) {
            return;
        }
        Cookie cookie = new Cookie(STORAGE_KEY, value);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 365);
        cookie.setHttpOnly(true);
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
    }

    /** Resolves a semantic colour for the active palette. */
    public static String color(UI ui, Color color) {
        Palette palette = isDark(ui) ? DARK : LIGHT;
        return switch (color) {
            case BACKGROUND -> palette.background;
            case CARD -> palette.card;
            case PRIMARY -> palette.primary;
            case PRIMARY_HOVER -> palette.primaryHover;
            case TEXT -> palette.text;
            case MUTED -> palette.muted;
            case BORDER -> palette.border;
            case SAFE -> SAFE;
            case WARNING -> WARNING;
            case DANGER -> DANGER;
            case EXCUSED -> EXCUSED;
        };
    }

    /** Returns the CSS card shadow token. */
    public static String cardShadow(UI ui) {
        return isDark(ui) ? "0 12px 28px rgba(0,0,0,0.28)" : "0 8px 24px rgba(17,24,39,0.08)";
    }
}
