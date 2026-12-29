package com.ambulancepro.web;

import com.ambulancepro.domain.CodeRole;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.repository.PermisRepository;
import com.ambulancepro.repository.SessionRepository;
import com.ambulancepro.service.CompteForm;
import com.ambulancepro.service.CompteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;

/** « Gérer les comptes et les rôles » and the session log. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CompteService comptes;
    private final PermisRepository permis;
    private final SessionRepository sessions;

    public AdminController(CompteService comptes, PermisRepository permis, SessionRepository sessions) {
        this.comptes = comptes;
        this.permis = permis;
        this.sessions = sessions;
    }

    @GetMapping("/comptes")
    public String liste(Model model) {
        model.addAttribute("form", new CompteForm());
        return afficher(model);
    }

    @PostMapping("/comptes")
    public String creer(@Valid @ModelAttribute("form") CompteForm form, BindingResult erreurs, Model model,
                        RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            return afficher(model);
        }
        try {
            var u = comptes.creer(form);
            flash.addFlashAttribute("succes", "Compte " + u.getLogin() + " créé.");
            return "redirect:/admin/comptes";
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            return afficher(model);
        }
    }

    @PostMapping("/comptes/{id}/bloquer")
    public String bloquer(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        comptes.bloquer(id, auth.getName());
        flash.addFlashAttribute("succes", "Compte bloqué.");
        return "redirect:/admin/comptes";
    }

    @PostMapping("/comptes/{id}/debloquer")
    public String debloquer(@PathVariable Long id, RedirectAttributes flash) {
        comptes.debloquer(id);
        flash.addFlashAttribute("succes", "Compte débloqué.");
        return "redirect:/admin/comptes";
    }

    @PostMapping("/comptes/{id}/mot-de-passe")
    public String motDePasse(@PathVariable Long id, @RequestParam String nouveau, RedirectAttributes flash) {
        comptes.reinitialiserMotDePasse(id, nouveau);
        flash.addFlashAttribute("succes", "Mot de passe réinitialisé et compte débloqué.");
        return "redirect:/admin/comptes";
    }

    @GetMapping("/sessions")
    public String sessions(Model model) {
        model.addAttribute("menu", "ad-sessions");
        model.addAttribute("sessions", sessions.findTop100ByOrderByDateDebutDesc());
        return "admin/sessions";
    }

    private String afficher(Model model) {
        model.addAttribute("menu", "ad-comptes");
        model.addAttribute("comptes", comptes.comptes());
        model.addAttribute("permis", permis.findAll(Sort.by("categorie")));
        model.addAttribute("types", Arrays.stream(CodeRole.values()).filter(c -> c != CodeRole.ADMIN).toList());
        return "admin/comptes";
    }
}
