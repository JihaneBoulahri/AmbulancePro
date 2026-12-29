package com.ambulancepro.security;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.springframework.stereotype.Component;

/** Closes the Session entity when the HTTP session times out. */
@Component
public class ExpirationSessionListener implements HttpSessionListener {

    private final SessionService sessions;

    public ExpirationSessionListener(SessionService sessions) {
        this.sessions = sessions;
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        sessions.fermer((String) event.getSession().getAttribute(SessionService.ATTRIBUT_JETON));
    }
}
