package com.ambulancepro.web;

import com.ambulancepro.domain.DemandeTransport;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.domain.Vehicule;
import com.ambulancepro.repository.AppareillageMedicalRepository;
import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.repository.EntreprisePartenaireRepository;
import com.ambulancepro.repository.VehiculeRepository;
import com.ambulancepro.security.EmployeCourant;
import com.ambulancepro.service.DemandeForm;
import com.ambulancepro.service.DemandeService;
import com.ambulancepro.service.EtablissementService;
import com.ambulancepro.service.PlanningService;
import jakarta.validation.Valid;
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

import java.util.List;

/** Use cases « Saisir demande urgente », « Traiter une demande », « Transmettre à un partenaire ». */
@Controller
@RequestMapping("/planning")
public class PlanningController {

    private final PlanningService planning;
    private final DemandeService demandeService;
    private final DemandeTransportRepository demandes;
    private final VehiculeRepository vehicules;
    private final EntreprisePartenaireRepository partenaires;
    private final EtablissementService etablissements;
    private final AppareillageMedicalRepository appareillages;
    private final EmployeCourant courant;

    public PlanningController(PlanningService planning, DemandeService demandeService,
                              DemandeTransportRepository demandes, VehiculeRepository vehicules,
                              EntreprisePartenaireRepository partenaires, EtablissementService etablissements,
                              AppareillageMedicalRepository appareillages, EmployeCourant courant) {
        this.planning = planning;
        this.demandeService = demandeService;
        this.demandes = demandes;
        this.vehicules = vehicules;
        this.partenaires = partenaires;
        this.etablissements = etablissements;
        this.appareillages = appareillages;
        this.courant = courant;
    }

    @GetMapping
    public String aTraiter(Model model) {
        model.addAttribute("menu", "pl-liste");
        model.addAttribute("demandes", planning.demandesATraiter());
        return "planning/a-traiter";
    }

    @GetMapping("/historique")
    public String historique(Model model) {
        model.addAttribute("menu", "pl-historique");
        model.addAttribute("demandes", demandes.findAllByOrderByDateSaisieDesc());
        return "planning/historique";
    }

    @GetMapping("/urgence")
    public String formulaireUrgence(Model model) {
        model.addAttribute("form", new DemandeForm());
        return afficherUrgence(model);
    }

    @PostMapping("/urgence")
    public String saisirUrgence(@Valid @ModelAttribute("form") DemandeForm form, BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            return afficherUrgence(model);
        }
        try {
            DemandeTransport d = demandeService.saisirUrgente(form, courant.planning());
            return "redirect:/planning/demandes/" + d.getId();
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            return afficherUrgence(model);
        }
    }

    /** Processing screen: the request, compatible vehicles, then compatible drivers for the chosen vehicle. */
    @GetMapping("/demandes/{id}")
    public String traiter(@PathVariable Long id, @RequestParam(required = false) Long vehicule, Model model) {
        DemandeTransport d = planning.demande(id);
        model.addAttribute("menu", "pl-liste");
        model.addAttribute("d", d);
        if (d.estATraiter()) {
            List<Vehicule> compatibles = planning.vehiculesCompatibles(d);
            model.addAttribute("vehicules", compatibles);
            Vehicule choisi = vehicule == null ? null
                    : compatibles.stream().filter(v -> v.getId().equals(vehicule)).findFirst().orElse(null);
            model.addAttribute("vehiculeChoisi", choisi);
            if (choisi != null) {
                model.addAttribute("chauffeurs", planning.chauffeursCompatibles(d, choisi));
            }
            model.addAttribute("partenaires", partenaires.findAllByOrderByNom());
        }
        return "planning/traiter";
    }

    @PostMapping("/demandes/{id}/prendre")
    public String prendreEnCharge(@PathVariable Long id, RedirectAttributes flash) {
        DemandeTransport d = planning.prendreEnCharge(id, courant.planning());
        flash.addFlashAttribute("succes", "Vous traitez la demande " + d.getNumero() + ".");
        return "redirect:/planning/demandes/" + id;
    }

    @PostMapping("/demandes/{id}/affecter")
    public String affecter(@PathVariable Long id, @RequestParam Long vehiculeId,
                           @RequestParam(required = false) Long principalId,
                           @RequestParam(required = false) Long remplacantId, RedirectAttributes flash) {
        Transport t = planning.affecter(id, vehiculeId, principalId, remplacantId, courant.planning());
        flash.addFlashAttribute("succes", "Demande " + t.getDemande().getNumero()
                + " traitée et confirmée : message envoyé à " + t.getDemande().getEtablissement().getNom() + ".");
        return "redirect:/planning/demandes/" + id;
    }

    @PostMapping("/demandes/{id}/transmettre")
    public String transmettre(@PathVariable Long id, @RequestParam(required = false) Long partenaireId,
                              @RequestParam(required = false) String motif, RedirectAttributes flash) {
        if (partenaireId == null) {
            throw new RegleMetierException("Choisissez une entreprise partenaire.");
        }
        var t = planning.transmettreAuPartenaire(id, partenaireId, motif, courant.planning());
        flash.addFlashAttribute("succes", "Demande transmise à " + t.getPartenaire().getNom() + ".");
        return "redirect:/planning/demandes/" + id;
    }

    private String afficherUrgence(Model model) {
        model.addAttribute("menu", "pl-urgence");
        model.addAttribute("etablissements", etablissements.utilisables());
        model.addAttribute("appareillages", appareillages.findAllByOrderByLibelle());
        model.addAttribute("urgent", true);
        model.addAttribute("action", "/planning/urgence");
        return "demande-form";
    }
}
