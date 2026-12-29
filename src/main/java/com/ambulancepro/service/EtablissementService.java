package com.ambulancepro.service;

import com.ambulancepro.domain.Adresse;
import com.ambulancepro.domain.DemandeCreation;
import com.ambulancepro.domain.EtablissementSante;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.ServiceFacturation;
import com.ambulancepro.domain.StatutCreation;
import com.ambulancepro.domain.StatutEtablissement;
import com.ambulancepro.repository.DemandeCreationRepository;
import com.ambulancepro.repository.EtablissementSanteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Sequence 4 and the billing service's management of the establishments repository. */
@Service
@Transactional
public class EtablissementService {

    private final EtablissementSanteRepository etablissements;
    private final DemandeCreationRepository demandesCreation;

    public EtablissementService(EtablissementSanteRepository etablissements,
                                DemandeCreationRepository demandesCreation) {
        this.etablissements = etablissements;
        this.demandesCreation = demandesCreation;
    }

    /** For the request forms: every establishment that was not refused. */
    @Transactional(readOnly = true)
    public List<EtablissementSante> utilisables() {
        return etablissements.findByStatutNotOrderByNom(StatutEtablissement.REFUSE);
    }

    @Transactional(readOnly = true)
    public List<EtablissementSante> tous() {
        return etablissements.findAll(Sort.by("nom"));
    }

    @Transactional(readOnly = true)
    public List<DemandeCreation> creationsAValider() {
        return demandesCreation.findByStatutOrderByDateDemande(StatutCreation.EN_ATTENTE);
    }

    public EtablissementSante creer(String reference, String nom, String email, String telephone,
                                    String rue, String ville, String codePostal, ServiceFacturation sf) {
        if (reference == null || reference.isBlank() || nom == null || nom.isBlank()) {
            throw new RegleMetierException("La référence et le nom sont obligatoires.");
        }
        if (etablissements.existsByReference(reference.trim())) {
            throw new RegleMetierException("La référence " + reference.trim() + " existe déjà.");
        }
        return etablissements.save(EtablissementSante.creerParFacturation(reference.trim(), nom.trim(), email,
                telephone, new Adresse(rue, ville, codePostal), sf));
    }

    public DemandeCreation validerCreation(Long demandeCreationId, ServiceFacturation sf) {
        DemandeCreation dc = demandeCreation(demandeCreationId);
        dc.valider(sf);
        return dc;
    }

    public DemandeCreation refuserCreation(Long demandeCreationId, String motif, ServiceFacturation sf) {
        DemandeCreation dc = demandeCreation(demandeCreationId);
        dc.refuser(sf, motif);
        return dc;
    }

    private DemandeCreation demandeCreation(Long id) {
        return demandesCreation.findById(id)
                .orElseThrow(() -> new RegleMetierException("Demande de création introuvable."));
    }
}
