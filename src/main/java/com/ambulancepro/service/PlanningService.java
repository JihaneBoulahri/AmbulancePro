package com.ambulancepro.service;

import com.ambulancepro.domain.Chauffeur;
import com.ambulancepro.domain.DemandeTransport;
import com.ambulancepro.domain.EntreprisePartenaire;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.ServicePlanning;
import com.ambulancepro.domain.StatutDemande;
import com.ambulancepro.domain.Transmission;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.domain.Vehicule;
import com.ambulancepro.repository.ChauffeurRepository;
import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.repository.EntreprisePartenaireRepository;
import com.ambulancepro.repository.TransmissionRepository;
import com.ambulancepro.repository.TransportRepository;
import com.ambulancepro.repository.VehiculeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.List;

/** « Traiter une demande de transport » (sequence 1, second part). */
@Service
@Transactional
public class PlanningService {

    /** A vehicle or driver is busy if one of its transports starts less than this before/after. */
    static final Duration CRENEAU = Duration.ofHours(2);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH'h'mm");

    private final DemandeTransportRepository demandes;
    private final VehiculeRepository vehicules;
    private final ChauffeurRepository chauffeurs;
    private final TransportRepository transports;
    private final TransmissionRepository transmissions;
    private final EntreprisePartenaireRepository partenaires;
    private final TarifService tarifs;
    private final MessagerieService messagerie;

    public PlanningService(DemandeTransportRepository demandes, VehiculeRepository vehicules,
                           ChauffeurRepository chauffeurs, TransportRepository transports,
                           TransmissionRepository transmissions, EntreprisePartenaireRepository partenaires,
                           TarifService tarifs, MessagerieService messagerie) {
        this.demandes = demandes;
        this.vehicules = vehicules;
        this.chauffeurs = chauffeurs;
        this.transports = transports;
        this.transmissions = transmissions;
        this.partenaires = partenaires;
        this.tarifs = tarifs;
        this.messagerie = messagerie;
    }

    @Transactional(readOnly = true)
    public List<DemandeTransport> demandesATraiter() {
        return demandes.findByStatutInOrderByUrgentDescDateHeurePrevue(
                EnumSet.of(StatutDemande.ENREGISTREE, StatutDemande.EN_COURS_DE_TRAITEMENT));
    }

    public DemandeTransport prendreEnCharge(Long demandeId, ServicePlanning sp) {
        DemandeTransport d = demande(demandeId);
        d.demarrerTraitement(sp);
        return d;
    }

    /** Vehicles in service whose positions and equipment fit the request, free at that time. */
    @Transactional(readOnly = true)
    public List<Vehicule> vehiculesCompatibles(DemandeTransport d) {
        LocalDateTime[] c = creneau(d);
        return vehicules.findByEnServiceTrueOrderByImmatriculation().stream()
                .filter(v -> v.convientPour(d))
                .filter(v -> !transports.vehiculeOccupe(v, c[0], c[1]))
                .toList();
    }

    /** Drivers holding the permit required by the vehicle, free at that time. */
    @Transactional(readOnly = true)
    public List<Chauffeur> chauffeursCompatibles(DemandeTransport d, Vehicule v) {
        LocalDateTime[] c = creneau(d);
        return chauffeurs.findAllByOrderByNom().stream()
                .filter(ch -> ch.possedePermis(v.getPermisRequis()))
                .filter(ch -> !transports.chauffeurOccupe(ch, c[0], c[1]))
                .toList();
    }

    public Transport affecter(Long demandeId, Long vehiculeId, Long principalId, Long remplacantId,
                              ServicePlanning sp) {
        DemandeTransport d = prendreEnCharge(demandeId, sp);
        Vehicule v = vehicules.findById(vehiculeId)
                .orElseThrow(() -> new RegleMetierException("Choisissez un véhicule."));
        if (!vehiculesCompatibles(d).contains(v)) {
            throw new RegleMetierException("Le véhicule " + v.getImmatriculation() + " n'est plus disponible.");
        }
        Chauffeur principal = chauffeur(principalId, "principal");
        Chauffeur remplacant = chauffeur(remplacantId, "remplaçant");
        List<Chauffeur> libres = chauffeursCompatibles(d, v);
        for (Chauffeur c : List.of(principal, remplacant)) {
            if (!libres.contains(c)) {
                throw new RegleMetierException(c.getNomComplet() + " n'est pas disponible pour ce transport "
                        + "ou n'a pas le permis " + v.getPermisRequis().getCategorie() + ".");
            }
        }
        Transport t = transports.save(new Transport(d, v, principal, remplacant, tarifs.montant(d)));
        d.marquerTraitee();
        envoyerConfirmation(d, t);
        d.marquerConfirmee();
        return t;
    }

    /** Allowed only when no vehicle or driver can be assigned (extend « Transmettre à un partenaire »). */
    public Transmission transmettreAuPartenaire(Long demandeId, Long partenaireId, String motif, ServicePlanning sp) {
        DemandeTransport d = prendreEnCharge(demandeId, sp);
        EntreprisePartenaire p = partenaires.findById(partenaireId)
                .orElseThrow(() -> new RegleMetierException("Choisissez une entreprise partenaire."));
        Transmission t = transmissions.save(d.transmettreAuPartenaire(p,
                motif == null || motif.isBlank() ? "Aucun véhicule ou chauffeur disponible" : motif.trim()));
        messagerie.envoyer(p.getEmail(), "Demande de transport " + d.getNumero() + " transmise par AmbulancePro",
                "Bonjour " + p.getContact() + ",\n\nAmbulancePro vous transmet la demande " + d.getNumero()
                        + " prévue le " + FORMAT.format(d.getDateHeurePrevue()) + ".\n"
                        + "Patient : " + d.getPatient().getNomComplet() + "\n"
                        + "Départ : " + d.getDepart().formater() + "\nArrivée : " + d.getArrivee().formater() + "\n"
                        + "Transport " + d.getCondition().getPosition().getLibelle().toLowerCase() + ".\n"
                        + "Motif : " + t.getMotif());
        return t;
    }

    private void envoyerConfirmation(DemandeTransport d, Transport t) {
        messagerie.envoyer(d.getEtablissement().getEmail(),
                "Confirmation de la demande de transport " + d.getNumero(),
                "Bonjour,\n\nLa demande " + d.getNumero() + " pour " + d.getPatient().getNomComplet()
                        + " est confirmée pour le " + FORMAT.format(d.getDateHeurePrevue()) + ".\n"
                        + "Véhicule : " + t.getVehicule().getImmatriculation() + " ("
                        + t.getVehicule().getType().getLibelle() + ")\n"
                        + "Chauffeur : " + t.getPrincipal().getNomComplet()
                        + " (remplaçant : " + t.getRemplacant().getNomComplet() + ")\n\nAmbulancePro");
    }

    @Transactional(readOnly = true)
    public DemandeTransport demande(Long id) {
        return demandes.findById(id).orElseThrow(() -> new RegleMetierException("Demande introuvable."));
    }

    private Chauffeur chauffeur(Long id, String role) {
        if (id == null) {
            throw new RegleMetierException("Choisissez le chauffeur " + role + ".");
        }
        return chauffeurs.findById(id).orElseThrow(() -> new RegleMetierException("Chauffeur introuvable."));
    }

    private static LocalDateTime[] creneau(DemandeTransport d) {
        return new LocalDateTime[]{d.getDateHeurePrevue().minus(CRENEAU), d.getDateHeurePrevue().plus(CRENEAU)};
    }
}
