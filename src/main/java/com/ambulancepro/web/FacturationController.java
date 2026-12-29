package com.ambulancepro.web;

import com.ambulancepro.domain.DemandeCreation;
import com.ambulancepro.domain.EtablissementSante;
import com.ambulancepro.domain.Facture;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.repository.EtablissementSanteRepository;
import com.ambulancepro.security.EmployeCourant;
import com.ambulancepro.service.EtablissementService;
import com.ambulancepro.service.FacturationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** Sequences 3 and 4: invoices and the establishments repository. */
@Controller
@RequestMapping("/facturation")
public class FacturationController {

    private final FacturationService facturation;
    private final EtablissementService etablissements;
    private final EtablissementSanteRepository etablissementRepo;
    private final EmployeCourant courant;

    public FacturationController(FacturationService facturation, EtablissementService etablissements,
                                 EtablissementSanteRepository etablissementRepo, EmployeCourant courant) {
        this.facturation = facturation;
        this.etablissements = etablissements;
        this.etablissementRepo = etablissementRepo;
        this.courant = courant;
    }

    @GetMapping
    public String accueil(Model model) {
        model.addAttribute("menu", "fa-factures");
        model.addAttribute("aFacturer", facturation.aFacturer());
        model.addAttribute("factures", facturation.toutes());
        return "facturation/accueil";
    }

    /** « Sélectionner un établissement »: preview of what the invoice will contain. */
    @GetMapping("/etablissements/{id}/apercu")
    public String apercu(@PathVariable Long id, Model model) {
        EtablissementSante e = etablissementRepo.findById(id)
                .orElseThrow(() -> new RegleMetierException("Établissement introuvable."));
        List<Transport> ts = facturation.transportsAFacturer(id);
        model.addAttribute("menu", "fa-factures");
        model.addAttribute("etablissement", e);
        model.addAttribute("transports", ts);
        model.addAttribute("total", FacturationService.total(ts));
        return "facturation/apercu";
    }

    @PostMapping("/etablissements/{id}/generer")
    public String generer(@PathVariable Long id, RedirectAttributes flash) {
        Facture f = facturation.generer(id, courant.facturation());
        flash.addFlashAttribute("succes", "Facture " + f.getNumero() + " générée : contrôlez-la.");
        return "redirect:/facturation/factures/" + f.getId();
    }

    @GetMapping("/factures/{id}")
    public String facture(@PathVariable Long id, Model model) {
        model.addAttribute("menu", "fa-factures");
        model.addAttribute("f", facturation.facture(id));
        return "facturation/facture";
    }

    @PostMapping("/factures/{id}/controler")
    public String controler(@PathVariable Long id, RedirectAttributes flash) {
        facturation.controler(id);
        flash.addFlashAttribute("succes", "Facture contrôlée : validez-la ou rejetez-la.");
        return "redirect:/facturation/factures/" + id;
    }

    @PostMapping("/factures/{id}/valider")
    public String valider(@PathVariable Long id, RedirectAttributes flash) {
        facturation.valider(id);
        flash.addFlashAttribute("succes", "Facture validée : elle peut être transmise.");
        return "redirect:/facturation/factures/" + id;
    }

    @PostMapping("/factures/{id}/rejeter")
    public String rejeter(@PathVariable Long id, @RequestParam(required = false) String motif,
                          RedirectAttributes flash) {
        facturation.rejeter(id, motif);
        flash.addFlashAttribute("succes", "Facture rejetée : ses transports pourront être refacturés.");
        return "redirect:/facturation/factures/" + id;
    }

    @PostMapping("/factures/{id}/transmettre")
    public String transmettre(@PathVariable Long id, RedirectAttributes flash) {
        Facture f = facturation.transmettre(id);
        flash.addFlashAttribute("succes", "Facture transmise par voie électronique à " + f.getEtablissement().getNom()
                + " (" + f.getEtablissement().getEmail() + ").");
        return "redirect:/facturation/factures/" + id;
    }

    // ---------------------------------------------------------------- établissements

    @GetMapping("/etablissements")
    public String etablissements(Model model) {
        model.addAttribute("menu", "fa-etab");
        model.addAttribute("creations", etablissements.creationsAValider());
        model.addAttribute("etablissements", etablissements.tous());
        return "facturation/etablissements";
    }

    @PostMapping("/etablissements")
    public String creer(@RequestParam String reference, @RequestParam String nom,
                        @RequestParam(required = false) String email, @RequestParam(required = false) String telephone,
                        @RequestParam String rue, @RequestParam String ville, @RequestParam String codePostal,
                        RedirectAttributes flash) {
        EtablissementSante e = etablissements.creer(reference, nom, email, telephone, rue, ville, codePostal,
                courant.facturation());
        flash.addFlashAttribute("succes", "Établissement " + e.getNom() + " créé et validé.");
        return "redirect:/facturation/etablissements";
    }

    @PostMapping("/creations/{id}/valider")
    public String validerCreation(@PathVariable Long id, RedirectAttributes flash) {
        DemandeCreation dc = etablissements.validerCreation(id, courant.facturation());
        flash.addFlashAttribute("succes", "Création de " + dc.getEtablissement().getNom() + " validée.");
        return "redirect:/facturation/etablissements";
    }

    @PostMapping("/creations/{id}/refuser")
    public String refuserCreation(@PathVariable Long id, @RequestParam(required = false) String motif,
                                  RedirectAttributes flash) {
        DemandeCreation dc = etablissements.refuserCreation(id, motif, courant.facturation());
        flash.addFlashAttribute("succes", "Création de " + dc.getEtablissement().getNom() + " refusée.");
        return "redirect:/facturation/etablissements";
    }
}
