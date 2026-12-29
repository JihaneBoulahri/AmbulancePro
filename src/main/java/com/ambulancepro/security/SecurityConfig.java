package com.ambulancepro.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, ConnexionReussieHandler succes,
                                    DeconnexionHandler deconnexion) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/img/**", "/connexion", "/error").permitAll()
                .requestMatchers("/operateur/**").hasRole("OPERATEUR")
                .requestMatchers("/planning/**").hasRole("PLANNING")
                .requestMatchers("/chauffeur/**").hasRole("CHAUFFEUR")
                .requestMatchers("/facturation/**").hasRole("FACTURATION")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/connexion")
                .loginProcessingUrl("/connexion")
                .usernameParameter("login")
                .passwordParameter("motDePasse")
                .successHandler(succes)
                .failureHandler(echec()))
            .logout(logout -> logout
                .logoutUrl("/deconnexion")
                .addLogoutHandler(deconnexion)
                .logoutSuccessUrl("/connexion?deconnecte"))
            .exceptionHandling(e -> e.accessDeniedPage("/acces-refuse"))
            .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()));
        return http.build();
    }

    /** Distinguishes a locked account from wrong credentials on the login page. */
    private AuthenticationFailureHandler echec() {
        return (request, response, exception) -> {
            String raison = (exception instanceof LockedException || exception instanceof DisabledException)
                    ? "bloque" : "erreur";
            response.sendRedirect(request.getContextPath() + "/connexion?" + raison);
        };
    }
}
