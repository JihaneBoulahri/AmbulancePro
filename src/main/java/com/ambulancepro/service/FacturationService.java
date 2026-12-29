package com.ambulancepro.service;

import com.ambulancepro.domain.EtablissementSante;
import com.ambulancepro.domain.Facture;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.ServiceFacturation;
import com.ambulancepro.domain.StatutEtablissement;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.repository.EtablissementSanteRepository;
import com.ambulancepro.repository.FactureRepository;
import com.ambulancepro.repository.TransportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Sequence 3: generate, check, validate or reject, then send the invoice of one establishment. */
@Service
@Transactional
public class FacturationService {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final FactureRepository factures;
    private final TransportRepository transports;
    private final EtablissementSanteRepository etablissements;
    private final MessagerieService messagerie;

    public FacturationService(FactureRepository factures, TransportRepository transports,
                              EtablissementSanteRepository etablissements, MessagerieService messagerie) {
        this.factures = factures;
        this.transports = transports;
        this.etablissements = etablissements;
        this.messagerie = messagerie;
    }

    /** Establishments that are not refused, with the number of transports waiting to be billed. */
    @Transactional(readOnly = true)
    public Map<EtablissementSante, Integer> aFacturer() {
        Map<EtablissementSante, Integer> m = new LinkedHashMap<>();
        for (EtablissementSante e : etablissements.findByStatutNotOrderByNom(StatutEtablissement.REFUSE)) {
            m.put(e, transports.getTerminesNonFactures(e).size());
        }
        return m;
    }

    @Transactional(readOnly = true)
    public List<Transport> transportsAFacturer(Long etablissementId) {
        return transports.getTerminesNonFactures(etablissement(etablissementId));
    }

    public Facture generer(Long etablissementId, ServiceFacturation sf) {
        EtablissementSante e = etablissement(etablissementId);
        Facture f = factures.save(Facture.generer(e, transports.getTerminesNonFactures(e), sf));
        f.attribuerNumero(String.format("FA-%d-%05d", Year.now().getValue(), f.getId()));
        return f;
    }

    public Facture controler(Long id) {
        Facture f = facture(id);
        f.controler();
        return f;
    }

    public Facture valider(Long id) {
        Facture f = facture(id);
        f.valider();
        return f;
    }

    public Facture rejeter(Long id, String motif) {
        Facture f = facture(id);
        f.rejeter(motif);
        return f;
    }

    public Facture transmettre(Long id) {
        Facture f = facture(id);
        f.transmettre();
        StringBuilder lignes = new StringBuilder();
        for (Transport t : f.getTransports()) {
            lignes.append("- ").append(t.getDemande().getNumero()).append(" du ")
                    .append(JOUR.format(t.getDemande().getDateHeurePrevue())).append(" (")
                    .append(t.getDemande().getPatient().getNomComplet()).append(") : ")
                    .append(t.getMontant()).append(" €\n");
        }
        messagerie.envoyer(f.getEtablissement().getEmail(), "Facture " + f.getNumero() + " - AmbulancePro",
                "Bonjour,\n\nVeuillez trouver la facture " + f.getNumero() + " du " + JOUR.format(f.getDate())
                        + " pour les transports réalisés :\n" + lignes
                        + "Total : " + f.getMontantTotal() + " €\n\nService facturation AmbulancePro");
        return f;
    }

    @Transactional(readOnly = true)
    public List<Facture> toutes() {
        return factures.findAllByOrderByDateDescNumeroDesc();
    }

    @Transactional(readOnly = true)
    public Facture facture(Long id) {
        return factures.findById(id).orElseThrow(() -> new RegleMetierException("Facture introuvable."));
    }

    public static BigDecimal total(List<Transport> ts) {
        return ts.stream().map(Transport::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private EtablissementSante etablissement(Long id) {
        return etablissements.findById(id).orElseThrow(() -> new RegleMetierException("Établissement introuvable."));
    }
}
