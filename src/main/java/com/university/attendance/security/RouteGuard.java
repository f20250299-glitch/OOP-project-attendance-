package com.university.attendance.security;

import com.university.attendance.model.User;
import com.university.attendance.ui.auth.ChangePasswordView;
import com.university.attendance.ui.auth.LoginView;
import com.university.attendance.util.Theme;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterListener;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

@Component
public class RouteGuard implements VaadinServiceInitListener {
    private final AuthContext auth;

    public RouteGuard(AuthContext auth) {
        this.auth = auth;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            Theme.restore(uiEvent.getUI());
            uiEvent.getUI().addBeforeEnterListener(this::guard);
        });
    }

    private void guard(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();
        if (target.isAnnotationPresent(PublicRoute.class)) {
            return;
        }
        User user = auth.currentUser();
        if (user == null) {
            auth.rememberRequestedPath(event.getLocation().getPathWithQueryParameters());
            event.rerouteTo(LoginView.class);
            return;
        }
        if (user.isMustChangePassword() && target != ChangePasswordView.class) {
            event.rerouteTo(ChangePasswordView.class);
            return;
        }
        RoleAllowed allowed = target.getAnnotation(RoleAllowed.class);
        if (allowed == null || !auth.hasAnyRole(allowed.value())) {
            event.rerouteTo(user.getHomeRoute());
        }
    }
}
