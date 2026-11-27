package com.university.attendance.ui.layout;

import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.security.AuthContext;
import com.university.attendance.service.WarningService;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.QueryParameters;

import java.util.Locale;

public class MainLayout extends AppLayout implements AfterNavigationObserver {
    private final AuthContext auth;
    private final WarningService warnings;
    private final H1 title = new H1("Dashboard");
    private final Span subtitle = new Span("University Attendance Management");
    private final Button themeButton;
    private final Span alertDot = new Span();

    public MainLayout(AuthContext auth, WarningService warnings) {
        this.auth = auth;
        this.warnings = warnings;
        Theme.apply(UI.getCurrent(), Theme.isDark(UI.getCurrent()));
        Theme.restore(UI.getCurrent());
        setPrimarySection(Section.DRAWER);
        setDrawerOpened(false);
        getStyle().set("font-family", Theme.FONT_STACK);
        getStyle().set("--lumo-font-family", Theme.FONT_STACK);

        User user = auth.currentUser();
        SideNav navigation = new SideNav("Attendly");
        if (user != null && user.getRole() == Role.STUDENT) {
            navigation.addItem(new SideNavItem("Dashboard", "/student/dashboard", VaadinIcon.DASHBOARD.create()));
            navigation.addItem(new SideNavItem("Mark attendance", "/mark", VaadinIcon.QRCODE.create()));
            navigation.addItem(new SideNavItem("Leaves", "/leaves", VaadinIcon.CALENDAR.create()));
            navigation.addItem(new SideNavItem("Calendar", "/calendar", VaadinIcon.CALENDAR_CLOCK.create()));
            navigation.addItem(new SideNavItem("Change password", "/change-password", VaadinIcon.KEY.create()));
        } else if (user != null && user.getRole() == Role.TEACHER) {
            navigation.addItem(new SideNavItem("Dashboard", "/teacher/dashboard", VaadinIcon.DASHBOARD.create()));
            navigation.addItem(new SideNavItem("Live QR", "/teacher/live", VaadinIcon.QRCODE.create()));
            navigation.addItem(new SideNavItem("Roll call", "/teacher/roll-call", VaadinIcon.TABLE.create()));
            navigation.addItem(new SideNavItem("Students", "/teacher/students", VaadinIcon.USERS.create()));
            navigation.addItem(new SideNavItem("Corrections", "/corrections", VaadinIcon.EDIT.create()));
            navigation.addItem(new SideNavItem("Leaves", "/leaves", VaadinIcon.CALENDAR.create()));
            navigation.addItem(new SideNavItem("Calendar", "/calendar", VaadinIcon.CALENDAR_CLOCK.create()));
            navigation.addItem(new SideNavItem("Change password", "/change-password", VaadinIcon.KEY.create()));
        } else if (user != null) {
            navigation.addItem(new SideNavItem("Dashboard", "/admin/dashboard", VaadinIcon.DASHBOARD.create()));
            navigation.addItem(new SideNavItem("Users", "/admin/users", VaadinIcon.USERS.create()));
            navigation.addItem(new SideNavItem("Audit log", "/admin/audit", VaadinIcon.FILE_TEXT.create()));
            navigation.addItem(new SideNavItem("Leaves", "/leaves", VaadinIcon.CALENDAR.create()));
            navigation.addItem(new SideNavItem("Corrections", "/corrections", VaadinIcon.EDIT.create()));
            navigation.addItem(new SideNavItem("Calendar", "/calendar", VaadinIcon.CALENDAR_CLOCK.create()));
            navigation.addItem(new SideNavItem("Settings", "/admin/settings", VaadinIcon.COG.create()));
            navigation.addItem(new SideNavItem("Reports", "/admin/reports", VaadinIcon.DOWNLOAD.create()));
            navigation.addItem(new SideNavItem("Change password", "/change-password", VaadinIcon.KEY.create()));
        }
        navigation.getStyle().set("padding", Theme.SPACE_2);

        Div drawerBrand = new Div();
        Span logo = new Span("Attendly");
        logo.getStyle().set("font", "600 22px/1 " + Theme.FONT_STACK);
        logo.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.PRIMARY));
        drawerBrand.add(logo);
        drawerBrand.getStyle().set("padding", Theme.SPACE_3 + " " + Theme.SPACE_2 + " " + Theme.SPACE_1);
        addToDrawer(drawerBrand, navigation);

        title.getStyle().set("font", Theme.PAGE_TITLE);
        title.getStyle().set("margin", "0");
        title.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.TEXT));
        subtitle.getStyle().set("font", Theme.CAPTION);
        subtitle.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        Div titleBox = new Div(title, subtitle);
        titleBox.getStyle().set("display", "flex");
        titleBox.getStyle().set("flex-direction", "column");

        TextField search = new TextField();
        search.getElement().setAttribute("aria-label", "Search");
        search.setPlaceholder("Search");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setWidth("260px");
        search.addClassName("tertiary");
        search.addKeyPressListener(Key.ENTER, event -> {
            User current = auth.currentUser();
            if (current == null) {
                UI.getCurrent().navigate("login");
                return;
            }
            String target = switch (current.getRole()) {
                case ADMIN -> "admin/users";
                case TEACHER -> "teacher/students";
                case STUDENT -> "student/dashboard";
            };
            UI.getCurrent().navigate(target, QueryParameters.of("query", search.getValue().trim()));
        });

        Button themeToggle = new Button(Theme.isDark(UI.getCurrent())
                ? VaadinIcon.SUN.create() : VaadinIcon.MOON.create());
        themeToggle.addClickListener(event -> {
            Theme.toggle(UI.getCurrent());
            themeToggle.setIcon(Theme.isDark(UI.getCurrent())
                    ? VaadinIcon.SUN.create() : VaadinIcon.MOON.create());
        });
        themeToggle.addClassName("tertiary");
        themeButton = themeToggle;
        themeButton.setTooltipText("Toggle light and dark mode");

        Button bell = new Button(VaadinIcon.BELL.create(), event -> showAlerts());
        bell.addClassName("tertiary");
        bell.setTooltipText("Notifications");
        alertDot.getStyle().set("width", "8px");
        alertDot.getStyle().set("height", "8px");
        alertDot.getStyle().set("border-radius", "50%");
        alertDot.getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.DANGER));
        alertDot.getStyle().set("position", "absolute");
        alertDot.getStyle().set("top", "6px");
        alertDot.getStyle().set("right", "6px");
        alertDot.setVisible(false);

        Div bellWrapper = new Div(bell, alertDot);
        bellWrapper.getStyle().set("position", "relative");

        Div avatar = new Div();
        avatar.setText(user == null ? "?" : user.getInitials());
        avatar.getStyle().set("width", "34px");
        avatar.getStyle().set("height", "34px");
        avatar.getStyle().set("border-radius", "50%");
        avatar.getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.PRIMARY));
        avatar.getStyle().set("color", "#FFFFFF");
        avatar.getStyle().set("display", "flex");
        avatar.getStyle().set("align-items", "center");
        avatar.getStyle().set("justify-content", "center");
        avatar.getStyle().set("font", "600 12px/1 " + Theme.FONT_STACK);

        Span identity = new Span(user == null ? "" : user.getFullName() + " - " + roleName(user.getRole()));
        identity.getStyle().set("font", Theme.CAPTION);
        identity.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));

        HorizontalLayout userChip = new HorizontalLayout(avatar, identity);
        userChip.setAlignItems(FlexComponent.Alignment.CENTER);
        userChip.setSpacing(true);

        Button logout = new Button(VaadinIcon.SIGN_OUT.create(), event -> auth.signOut());
        logout.addClassName("tertiary");
        logout.setTooltipText("Sign out");

        HorizontalLayout navbar = new HorizontalLayout(
                new DrawerToggle(), titleBox, search, themeButton, bellWrapper, userChip, logout);
        navbar.setWidthFull();
        navbar.setAlignItems(FlexComponent.Alignment.CENTER);
        navbar.setSpacing(true);
        navbar.setPadding(true);
        navbar.getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        navbar.getStyle().set("border-bottom", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        navbar.expand(titleBox);
        addToNavbar(navbar);
        refreshAlertDot();
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        String path = event.getLocation().getPath();
        title.setText(titleFor(path));
        subtitle.setText(subtitleFor(path));
        refreshAlertDot();
    }

    private void showAlerts() {
        User user = auth.currentUser();
        Dialog dialog = new Dialog("Attendance alerts");
        if (user == null) {
            dialog.add(new Paragraph("Sign in to see your attendance alerts."));
        } else if (user.getRole() == Role.STUDENT) {
            var items = warnings.studentWarnings(user.getId());
            if (items.isEmpty()) {
                dialog.add(new Paragraph("No course is near the warning zone right now."));
            } else {
                UnorderedList list = new UnorderedList();
                for (var warning : items) {
                    list.add(new ListItem(warning.courseName() + " - " + percent(warning.percentage())
                            + ", " + warning.health().name().replace('_', ' ').toLowerCase(Locale.ROOT)
                            + ", " + guidance(warning.safeSkip(), warning.recovery())));
                }
                dialog.add(new Paragraph("Courses needing attention:"), list);
            }
        } else if (user.getRole() == Role.TEACHER) {
            var items = warnings.professorDefaulters(user.getId());
            if (items.isEmpty()) {
                dialog.add(new Paragraph("No student in your courses is below the threshold."));
            } else {
                UnorderedList list = new UnorderedList();
                for (var defaulter : items) {
                    list.add(new ListItem(defaulter.studentName() + " - " + defaulter.courseName()
                            + ", " + percent(defaulter.percentage()) + " attendance"));
                }
                dialog.add(new Paragraph("Students below the threshold:"), list);
            }
        } else {
            dialog.add(new Paragraph(
                    "Admin accounts do not have personal attendance alerts. Open the audit log to review campus activity."));
        }
        Button close = new Button("Close", event -> dialog.close());
        close.addClassName("tertiary");
        dialog.getFooter().add(close);
        dialog.open();
    }

    private static String guidance(int safeSkip, int recovery) {
        if (safeSkip > 0) {
            return safeSkip + " safe skips";
        }
        return recovery > 0 ? "recover in " + recovery + " classes" : "on track";
    }

    private static String percent(double value) {
        return String.format(Locale.US, "%.1f%%", value);
    }

    private void refreshAlertDot() {
        alertDot.setVisible(alertCount() > 0);
    }

    private int alertCount() {
        User user = auth.currentUser();
        if (user == null) {
            return 0;
        }
        if (user.getRole() == Role.STUDENT) {
            return warnings.studentWarnings(user.getId()).size();
        }
        if (user.getRole() == Role.TEACHER) {
            return warnings.professorDefaulters(user.getId()).size();
        }
        return 0;
    }

    private static String titleFor(String path) {
        if (path.startsWith("teacher/live")) {
            return "Live QR session";
        }
        if (path.startsWith("teacher/roll-call")) {
            return "Roll call";
        }
        if (path.startsWith("teacher/students")) {
            return "Student watchlist";
        }
        if (path.startsWith("admin/users")) {
            return "Users and courses";
        }
        if (path.startsWith("admin/audit")) {
            return "Audit log";
        }
        if (path.startsWith("admin/settings")) {
            return "Settings";
        }
        if (path.startsWith("admin/reports")) {
            return "Reports and exports";
        }
        if (path.startsWith("leaves")) {
            return "Leaves";
        }
        if (path.startsWith("corrections")) {
            return "Corrections";
        }
        if (path.startsWith("calendar")) {
            return "Calendar";
        }
        if (path.startsWith("change-password")) {
            return "Change password";
        }
        if (path.startsWith("mark")) {
            return "Mark attendance";
        }
        return "Dashboard";
    }

    private static String subtitleFor(String path) {
        if (path.startsWith("admin")) {
            return "Campus-wide attendance control";
        }
        if (path.startsWith("teacher")) {
            return "Teach, mark and monitor your classes";
        }
        if (path.startsWith("leaves")) {
            return "Absences and excused classes";
        }
        if (path.startsWith("corrections")) {
            return "Review and request attendance fixes";
        }
        if (path.startsWith("calendar")) {
            return "Your classes and sessions";
        }
        if (path.startsWith("mark") || path.startsWith("change-password")) {
            return "Quick action";
        }
        return "Your semester at a glance";
    }

    private static String roleName(Role role) {
        return switch (role) {
            case ADMIN -> "Admin";
            case TEACHER -> "Teacher";
            case STUDENT -> "Student";
        };
    }
}
