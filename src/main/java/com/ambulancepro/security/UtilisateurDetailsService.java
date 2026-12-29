package com.ambulancepro.security;

import com.ambulancepro.domain.Utilisateur;
import com.ambulancepro.repository.UtilisateurRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** « rechercherParLogin » of the authentication sequence diagram. */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public UserDetails loadUserByUsername(String login) {
        Utilisateur u = utilisateurs.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException(login));
        return User.withUsername(u.getLogin())
                .password(u.getMotDePasseHash())
                .accountLocked(!u.isActif())
                .authorities(u.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getCode().name())).toList())
                .build();
    }
}
