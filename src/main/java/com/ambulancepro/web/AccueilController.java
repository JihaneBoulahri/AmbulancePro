package com.ambulancepro.web;

import com.ambulancepro.domain.StatutDemande;
import com.ambulancepro.domain.StatutFacture;
import com.ambulancepro.domain.StatutTransport;
import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.repository.FactureRepository;
import com.ambulancepro.repository.MessageEnvoyeRepository;
import com.ambulancepro.repository.TransportRepository;
import com.ambulancepro.security.EmployeCourant;
import com.ambulancepro.service.EtablissementService;
import com.ambulancepro.service.SuiviTransportService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.EnumSet;

@Controller
public class AccueilController {

    private final DemandeTransportRepository demandes;
    private final TransportRepository transports;
    private final FactureRepository factures;
    private final MessageEnvoyeRepository messages;
    private final EtablissementService etablissements;
    private final SuiviTransportService suivi;
    private final EmployeCourant courant;

    public AccueilController(DemandeTransportRepository demandes, TransportRepository transports,
                             FactureRepository factures, MessageEnvoyeRepository messages,
                             EtablissementService etablissements, SuiviTransportService suivi,
                             EmployeCourant courant) {
        this.demandes = demandes;
        this.transports = transports;
        this.factures = factures;
        this.messages = messages;
        this.etablissements = etablissements;
        this.suivi = suivi;
        this.courant = courant;
    }

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse(Model model) {
        model.addAttribute("menu", "");
        return "acces-refuse";
    }

    /** Dashboard: one block per role of the user, with the numbers that need attention. */
    @GetMapping("/")
    public String accueil(Authentication auth, Model model) {
        model.addAttribute("menu", "accueil");
        model.addAttribute("aTraiter", demandes.countByStatut(StatutDemande.ENREGISTREE)
                + demandes.countByStatut(StatutDemande.EN_COURS_DE_TRAITEMENT));
        model.addAttribute("planifies", transports.countByStatut(StatutTransport.PLANIFIE));
        model.addAttribute("enCours", transports.countByStatut(StatutTransport.EN_COURS));
        model.addAttribute("aFacturer", transports.countByStatut(StatutTransport.TERMINE));
        model.addAttribute("facturesOuvertes", factures.countByStatutIn(
                EnumSet.of(StatutFacture.GENEREE, StatutFacture.CONTROLEE, StatutFacture.VALIDEE)));
        model.addAttribute("creationsAValider", etablissements.creationsAValider().size());
        model.addAttribute("messages", messages.count());
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CHAUFFEUR"))) {
            model.addAttribute("mesTransports", suivi.aRealiser(courant.chauffeur()).size());
        }
        return "accueil";
    }
}
