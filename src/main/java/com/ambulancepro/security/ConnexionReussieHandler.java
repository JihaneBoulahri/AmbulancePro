package com.ambulancepro.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** After a good login: reset the failure counter, open a Session, go to the home page of the role. */
@Component
public class ConnexionReussieHandler implements AuthenticationSuccessHandler {

    private final SessionService sessions;

    public ConnexionReussieHandler(SessionService sessions) {
        this.sessions = sessions;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication auth) throws IOException {
        String jeton = sessions.ouvrir(auth.getName(), request.getRemoteAddr());
        request.getSession().setAttribute(SessionService.ATTRIBUT_JETON, jeton);
        response.sendRedirect(request.getContextPath() + "/");
    }
}
