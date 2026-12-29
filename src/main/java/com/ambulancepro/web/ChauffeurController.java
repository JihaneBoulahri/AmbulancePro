package com.ambulancepro.web;

import com.ambulancepro.domain.Transport;
import com.ambulancepro.security.EmployeCourant;
import com.ambulancepro.service.SuiviTransportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The driver's « équipement mobile » (sequence 2). */
@Controller
@RequestMapping("/chauffeur")
public class ChauffeurController {

    private final SuiviTransportService suivi;
    private final EmployeCourant courant;

    public ChauffeurController(SuiviTransportService suivi, EmployeCourant courant) {
        this.suivi = suivi;
        this.courant = courant;
    }

    @GetMapping
    public String mesTransports(Model model) {
        var c = courant.chauffeur();
        model.addAttribute("menu", "ch-liste");
        model.addAttribute("chauffeur", c);
        model.addAttribute("aRealiser", suivi.aRealiser(c));
        model.addAttribute("realises", suivi.realises(c));
        return "chauffeur/transports";
    }

    @PostMapping("/transports/{id}/debut")
    public String debut(@PathVariable Long id, RedirectAttributes flash) {
        Transport t = suivi.declarerDebut(id, courant.chauffeur());
        flash.addFlashAttribute("succes", "Début du transport " + t.getDemande().getNumero() + " enregistré.");
        return "redirect:/chauffeur";
    }

    @PostMapping("/transports/{id}/fin")
    public String fin(@PathVariable Long id, RedirectAttributes flash) {
        Transport t = suivi.declarerFin(id, courant.chauffeur());
        flash.addFlashAttribute("succes", "Transport " + t.getDemande().getNumero()
                + " terminé. Vous pouvez ajouter un retard ou un commentaire.");
        return "redirect:/chauffeur";
    }

    @PostMapping("/transports/{id}/infos")
    public String infos(@PathVariable Long id, @RequestParam(required = false) Integer retard,
                        @RequestParam(required = false) String commentaires, RedirectAttributes flash) {
        suivi.saisirInformations(id, retard, commentaires, courant.chauffeur());
        flash.addFlashAttribute("succes", "Indications enregistrées.");
        return "redirect:/chauffeur";
    }
}
