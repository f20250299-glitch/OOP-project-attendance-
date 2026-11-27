package com.university.attendance.ui.auth;

import com.university.attendance.security.AuthContext;
import com.university.attendance.security.PublicRoute;
import com.university.attendance.model.User;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route("")
@PublicRoute
public class RootView extends Div implements BeforeEnterObserver {
    private final AuthContext auth;

    public RootView(AuthContext auth) {
        this.auth = auth;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = auth.currentUser();
        if (user == null) {
            event.rerouteTo(LoginView.class);
        } else {
            event.rerouteTo(user.getHomeRoute());
        }
    }
}
