package com.ambulancepro.web;

import com.ambulancepro.domain.DemandeTransport;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.repository.AppareillageMedicalRepository;
import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.security.EmployeCourant;
import com.ambulancepro.service.DemandeForm;
import com.ambulancepro.service.DemandeService;
import com.ambulancepro.service.EtablissementService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Use case « Saisir demande non urgente » (+ extend « Créer un établissement »). */
@Controller
@RequestMapping("/operateur")
public class OperateurController {

    private final DemandeService demandeService;
    private final DemandeTransportRepository demandes;
    private final EtablissementService etablissements;
    private final AppareillageMedicalRepository appareillages;
    private final EmployeCourant courant;

    public OperateurController(DemandeService demandeService, DemandeTransportRepository demandes,
                               EtablissementService etablissements, AppareillageMedicalRepository appareillages,
                               EmployeCourant courant) {
        this.demandeService = demandeService;
        this.demandes = demandes;
        this.etablissements = etablissements;
        this.appareillages = appareillages;
        this.courant = courant;
    }

    @GetMapping
    public String mesDemandes(Model model) {
        model.addAttribute("menu", "op-liste");
        model.addAttribute("demandes", demandes.findBySaisieParOperateurOrderByDateSaisieDesc(courant.operateur()));
        return "operateur/demandes";
    }

    @GetMapping("/demandes/nouvelle")
    public String formulaire(Model model) {
        model.addAttribute("form", new DemandeForm());
        return afficherFormulaire(model);
    }

    @PostMapping("/demandes/nouvelle")
    public String saisir(@Valid @ModelAttribute("form") DemandeForm form, BindingResult erreurs, Model model,
                         RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            return afficherFormulaire(model);
        }
        DemandeTransport d;
        try {
            d = demandeService.saisirNonUrgente(form, courant.operateur());
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            return afficherFormulaire(model);
        }
        flash.addFlashAttribute("succes", "Demande " + d.getNumero() + " enregistrée"
                + (form.isNouvelEtablissement() ? " ; l'établissement est en attente de validation par la facturation."
                : "."));
        return "redirect:/operateur";
    }

    private String afficherFormulaire(Model model) {
        model.addAttribute("menu", "op-nouvelle");
        model.addAttribute("etablissements", etablissements.utilisables());
        model.addAttribute("appareillages", appareillages.findAllByOrderByLibelle());
        model.addAttribute("urgent", false);
        model.addAttribute("action", "/operateur/demandes/nouvelle");
        return "demande-form";
    }
}
