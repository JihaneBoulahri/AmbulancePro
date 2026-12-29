package com.ambulancepro.service;

import com.ambulancepro.domain.Chauffeur;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.StatutTransport;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.repository.TransportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

/** Sequence 2: the driver declares start and end of the transport from the mobile app. */
@Service
@Transactional
public class SuiviTransportService {

    private final TransportRepository transports;

    public SuiviTransportService(TransportRepository transports) {
        this.transports = transports;
    }

    @Transactional(readOnly = true)
    public List<Transport> aRealiser(Chauffeur c) {
        return transports.findPourChauffeur(c, EnumSet.of(StatutTransport.PLANIFIE, StatutTransport.EN_COURS));
    }

    @Transactional(readOnly = true)
    public List<Transport> realises(Chauffeur c) {
        List<Transport> faits = new ArrayList<>(
                transports.findPourChauffeur(c, EnumSet.of(StatutTransport.TERMINE, StatutTransport.FACTURE)));
        Collections.reverse(faits);   // most recent first
        return faits;
    }

    public Transport declarerDebut(Long transportId, Chauffeur c) {
        Transport t = transportDe(transportId, c);
        t.demarrer();
        return t;
    }

    public Transport declarerFin(Long transportId, Chauffeur c) {
        Transport t = transportDe(transportId, c);
        t.terminer();
        return t;
    }

    public Transport saisirInformations(Long transportId, Integer retard, String commentaires, Chauffeur c) {
        Transport t = transportDe(transportId, c);
        t.enregistrerInfos(retard, commentaires == null || commentaires.isBlank() ? null : commentaires.trim());
        return t;
    }

    /** Only the main or the replacement driver of a transport may act on it. */
    private Transport transportDe(Long id, Chauffeur c) {
        Transport t = transports.findById(id).orElseThrow(() -> new RegleMetierException("Transport introuvable."));
        if (!t.estAffecteA(c)) {
            throw new RegleMetierException("Ce transport ne vous est pas affecté.");
        }
        return t;
    }
}
