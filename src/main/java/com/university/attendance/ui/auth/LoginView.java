package com.university.attendance.ui.auth;

import com.university.attendance.exception.InvalidLoginException;
import com.university.attendance.model.Role;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.PublicRoute;
import com.university.attendance.service.AuthService;
import com.university.attendance.ui.components.JavaStyle;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route("login")
@PageTitle("Sign in - Attendance")
@PublicRoute
public class LoginView extends Div {
    private static final String SHAKE_CSS = """
            @keyframes attendance-shake {
              0%, 100% { transform: translateX(0); }
              20%, 60% { transform: translateX(-6px); }
              40%, 80% { transform: translateX(6px); }
            }
            .attendance-shake { animation: attendance-shake 0.32s ease-in-out; }
            """;

    private final AuthService authService;
    private final AuthContext auth;
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final RadioButtonGroup<Role> role = new RadioButtonGroup<>("Sign in as");
    private final Span error = new Span();

    public LoginView(AuthService authService, AuthContext auth) {
        this.authService = authService;
        this.auth = auth;
        Theme.apply(UI.getCurrent(), Theme.isDark(UI.getCurrent()));
        Theme.restore(UI.getCurrent());
        add(new JavaStyle(SHAKE_CSS));
        addClassNames(LumoUtility.Display.FLEX, LumoUtility.MinHeight.SCREEN);
        getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.BACKGROUND));
        getStyle().set("font-family", Theme.FONT_STACK);

        add(brandPanel(), formPanel());
        setWidthFull();
        setMinHeight("100vh");
    }

    private Div brandPanel() {
        Div panel = new Div();
        panel.getStyle().set("flex", "1 1 45%");
        panel.getStyle().set("background", "linear-gradient(145deg, #312E81 0%, #4F46E5 55%, #7C3AED 100%)");
        panel.getStyle().set("color", "#FFFFFF");
        panel.getStyle().set("padding", "72px 64px");
        panel.getStyle().set("display", "flex");
        panel.getStyle().set("flex-direction", "column");
        panel.getStyle().set("justify-content", "space-between");

        Div logo = new Div();
        Icon mark = VaadinIcon.ACADEMY_CAP.create();
        mark.setSize("28px");
        Span brand = new Span("Attendly");
        brand.getStyle().set("font", "600 22px/1 " + Theme.FONT_STACK);
        logo.add(mark, brand);
        logo.getStyle().set("display", "flex");
        logo.getStyle().set("align-items", "center");
        logo.getStyle().set("gap", Theme.SPACE_1);

        Div copy = new Div();
        H1 heading = new H1("Attendance that stays honest.");
        heading.getStyle().set("font", "600 44px/1.15 " + Theme.FONT_STACK);
        heading.getStyle().set("margin", "0 0 " + Theme.SPACE_2);
        Paragraph text = new Paragraph(
                "Live QR sessions, keyboard-first roll calls, transparent warnings and exportable reports in one calm workspace.");
        text.getStyle().set("font", Theme.BODY);
        text.getStyle().set("opacity", "0.86");
        copy.add(heading, text);

        VerticalLayout features = new VerticalLayout();
        features.setPadding(false);
        features.setSpacing(true);
        features.add(feature(VaadinIcon.QRCODE, "Rotating QR codes", "Thirty-second tokens with a five-second grace window."),
                feature(VaadinIcon.SHIELD, "Audited corrections", "Every edit records the actor, reason and previous value."),
                feature(VaadinIcon.CHART_LINE, "Live risk signals", "Safe-skip and recovery numbers update from each mark."));

        Div footer = new Div();
        footer.getStyle().set("font", Theme.CAPTION);
        footer.getStyle().set("opacity", "0.7");
        footer.setText("University Attendance Management - OOP project");
        panel.add(logo, copy, features, footer);
        return panel;
    }

    private Div feature(VaadinIcon icon, String title, String description) {
        Div row = new Div();
        Icon glyph = icon.create();
        glyph.setColor("rgba(255,255,255,0.9)");
        Div body = new Div();
        Span label = new Span(title);
        label.getStyle().set("font", Theme.CARD_TITLE);
        Span detail = new Span(description);
        detail.getStyle().set("font", Theme.CAPTION);
        detail.getStyle().set("opacity", "0.8");
        body.add(label, detail);
        body.getStyle().set("display", "flex");
        body.getStyle().set("flex-direction", "column");
        row.add(glyph, body);
        row.getStyle().set("display", "flex");
        row.getStyle().set("gap", Theme.SPACE_2);
        row.getStyle().set("align-items", "center");
        return row;
    }

    private Div formPanel() {
        Div panel = new Div();
        panel.getStyle().set("flex", "1 1 55%");
        panel.getStyle().set("display", "flex");
        panel.getStyle().set("align-items", "center");
        panel.getStyle().set("justify-content", "center");
        panel.getStyle().set("padding", Theme.SPACE_4);

        Div card = new Div();
        card.getStyle().set("width", "min(440px, 100%)");
        card.getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        card.getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        card.getStyle().set("border-radius", Theme.RADIUS_CARD);
        card.getStyle().set("box-shadow", Theme.cardShadow(UI.getCurrent()));
        card.getStyle().set("padding", "36px");

        H1 heading = new H1("Welcome back");
        heading.getStyle().set("font", "600 30px/1.2 " + Theme.FONT_STACK);
        heading.getStyle().set("margin", "0 0 6px");
        Paragraph subheading = new Paragraph("Choose your role and sign in to continue.");
        subheading.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        subheading.getStyle().set("margin", "0 0 " + Theme.SPACE_3);

        role.setItems(Role.values());
        role.setValue(Role.STUDENT);
        role.setRenderer(new com.vaadin.flow.data.renderer.TextRenderer<>(this::roleLabel));
        role.getStyle().set("margin-bottom", Theme.SPACE_2);

        username.setPlaceholder("e.g. student1");
        username.setWidthFull();
        username.setClearButtonVisible(true);
        password.setPlaceholder("Enter your password");
        password.setWidthFull();

        error.getElement().setAttribute("role", "alert");
        error.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.DANGER));
        error.getStyle().set("font", Theme.CAPTION);
        error.getStyle().set("min-height", "18px");
        error.setVisible(false);

        Button submit = new Button("Sign in", event -> signIn());
        submit.addClassName("primary");
        submit.setWidthFull();
        submit.getStyle().set("margin-top", Theme.SPACE_1);

        HorizontalLayout hints = new HorizontalLayout();
        hints.setWidthFull();
        hints.setJustifyContentMode(com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode.BETWEEN);
        Span hint = new Span("Demo: admin/admin123, teacher1/teacher123, student1/student123");
        hint.getStyle().set("font", Theme.CAPTION);
        hint.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        Button themeButton = new Button(Theme.isDark(UI.getCurrent())
                ? VaadinIcon.SUN.create() : VaadinIcon.MOON.create());
        themeButton.addClickListener(event -> {
            Theme.toggle(UI.getCurrent());
            themeButton.setIcon(Theme.isDark(UI.getCurrent())
                    ? VaadinIcon.SUN.create() : VaadinIcon.MOON.create());
        });
        themeButton.addClassName("tertiary");
        themeButton.setTooltipText("Toggle light and dark mode");
        hints.add(hint, themeButton);

        username.addValueChangeListener(event -> clearError());
        password.addValueChangeListener(event -> clearError());
        role.addValueChangeListener(event -> clearError());
        password.addKeyPressListener(com.vaadin.flow.component.Key.ENTER, event -> signIn());

        card.add(heading, subheading, role, username, password, error, submit, hints);
        panel.add(card);
        return panel;
    }

    private String roleLabel(Role value) {
        return switch (value) {
            case ADMIN -> "Admin";
            case TEACHER -> "Teacher";
            case STUDENT -> "Student";
        };
    }

    private void signIn() {
        clearError();
        if (role.getValue() == null || username.getValue().isBlank() || password.getValue().isEmpty()) {
            showError("Enter your username, password and role.");
            return;
        }
        try {
            var user = authService.login(username.getValue(), password.getValue(), role.getValue());
            auth.signIn(user);
            password.setValue("");
            if (user.isMustChangePassword()) {
                UI.getCurrent().navigate(ChangePasswordView.class);
                return;
            }
            String requested = normalize(auth.consumeRequestedPath());
            UI.getCurrent().navigate(requested.isEmpty() ? user.getHomeRoute() : requested);
        } catch (InvalidLoginException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        error.setText(message);
        error.setVisible(true);
        error.getElement().executeJs(
                "const el=$0; el.classList.remove('attendance-shake'); void el.offsetWidth; el.classList.add('attendance-shake');",
                error.getElement());
    }

    private void clearError() {
        error.setVisible(false);
        error.setText("");
        error.getElement().removeAttribute("class");
    }

    private static String normalize(String path) {
        if (path == null || path.isBlank()) {
            return "";
        }
        String clean = path.startsWith("/") ? path.substring(1) : path;
        return clean.startsWith("login") ? "" : clean;
    }
}
