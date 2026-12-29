package com.ambulancepro.service;

import com.ambulancepro.domain.Chauffeur;
import com.ambulancepro.domain.CodeRole;
import com.ambulancepro.domain.Employe;
import com.ambulancepro.domain.Operateur;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.Role;
import com.ambulancepro.domain.ServiceFacturation;
import com.ambulancepro.domain.ServicePlanning;
import com.ambulancepro.domain.Utilisateur;
import com.ambulancepro.repository.EmployeRepository;
import com.ambulancepro.repository.PermisRepository;
import com.ambulancepro.repository.RoleRepository;
import com.ambulancepro.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** « Gérer les comptes et les rôles » (administrator). */
@Service
@Transactional
public class CompteService {

    private final UtilisateurRepository utilisateurs;
    private final EmployeRepository employes;
    private final RoleRepository roles;
    private final PermisRepository permis;
    private final PasswordEncoder encoder;

    public CompteService(UtilisateurRepository utilisateurs, EmployeRepository employes, RoleRepository roles,
                         PermisRepository permis, PasswordEncoder encoder) {
        this.utilisateurs = utilisateurs;
        this.employes = employes;
        this.roles = roles;
        this.permis = permis;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> comptes() {
        return utilisateurs.findAllByOrderByLogin();
    }

    public Utilisateur creer(CompteForm f) {
        if (utilisateurs.existsByLogin(f.getLogin().trim())) {
            throw new RegleMetierException("Le login " + f.getLogin().trim() + " est déjà utilisé.");
        }
        if (employes.existsByMatricule(f.getMatricule().trim())) {
            throw new RegleMetierException("Le matricule " + f.getMatricule().trim() + " est déjà utilisé.");
        }
        if (f.getTypeEmploye() == CodeRole.ADMIN) {
            throw new RegleMetierException("Choisissez le métier de l'employé ; cochez « administrateur » en plus.");
        }
        Employe e = switch (f.getTypeEmploye()) {
            case OPERATEUR -> new Operateur(f.getMatricule().trim(), f.getNom(), f.getPrenom(), f.getEmail(), f.getTelephone());
            case PLANNING -> new ServicePlanning(f.getMatricule().trim(), f.getNom(), f.getPrenom(), f.getEmail(), f.getTelephone());
            case FACTURATION -> new ServiceFacturation(f.getMatricule().trim(), f.getNom(), f.getPrenom(), f.getEmail(), f.getTelephone());
            case CHAUFFEUR -> {
                if (f.getPermisIds().isEmpty()) {
                    throw new RegleMetierException("Un chauffeur doit posséder au moins un permis.");
                }
                Chauffeur c = new Chauffeur(f.getMatricule().trim(), f.getNom(), f.getPrenom(), f.getEmail(), f.getTelephone());
                permis.findAllById(f.getPermisIds()).forEach(c::ajouterPermis);
                yield c;
            }
            case ADMIN -> throw new IllegalStateException();
        };
        employes.save(e);
        Utilisateur u = new Utilisateur(f.getLogin().trim(), encoder.encode(f.getMotDePasse()), e);
        u.ajouterRole(role(f.getTypeEmploye()));
        if (f.isAdmin()) {
            u.ajouterRole(role(CodeRole.ADMIN));
        }
        return utilisateurs.save(u);
    }

    public void bloquer(Long id, String loginCourant) {
        Utilisateur u = utilisateur(id);
        if (u.getLogin().equals(loginCourant)) {
            throw new RegleMetierException("Vous ne pouvez pas bloquer votre propre compte.");
        }
        u.bloquer();
    }

    public void debloquer(Long id) {
        utilisateur(id).debloquer();
    }

    public void reinitialiserMotDePasse(Long id, String nouveau) {
        if (nouveau == null || nouveau.length() < 8) {
            throw new RegleMetierException("Le mot de passe doit faire au moins 8 caractères.");
        }
        Utilisateur u = utilisateur(id);
        u.changerMotDePasse(encoder.encode(nouveau));
        u.debloquer();
    }

    private Role role(CodeRole code) {
        return roles.findByCode(code).orElseGet(() -> roles.save(new Role(code)));
    }

    private Utilisateur utilisateur(Long id) {
        return utilisateurs.findById(id).orElseThrow(() -> new RegleMetierException("Compte introuvable."));
    }
}
