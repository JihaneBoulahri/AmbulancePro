package com.ambulancepro.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

@Component
public class DeconnexionHandler implements LogoutHandler {

    private final SessionService sessions;

    public DeconnexionHandler(SessionService sessions) {
        this.sessions = sessions;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication auth) {
        HttpSession s = request.getSession(false);
        if (s != null) {
            sessions.fermer((String) s.getAttribute(SessionService.ATTRIBUT_JETON));
        }
    }
}
