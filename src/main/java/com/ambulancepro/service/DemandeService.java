package com.ambulancepro.service;

import com.ambulancepro.domain.Adresse;
import com.ambulancepro.domain.ConditionTransport;
import com.ambulancepro.domain.DemandeCreation;
import com.ambulancepro.domain.DemandeTransport;
import com.ambulancepro.domain.EtablissementSante;
import com.ambulancepro.domain.Operateur;
import com.ambulancepro.domain.Patient;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.ServicePlanning;
import com.ambulancepro.domain.StatutEtablissement;
import com.ambulancepro.repository.AppareillageMedicalRepository;
import com.ambulancepro.repository.DemandeCreationRepository;
import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.repository.EtablissementSanteRepository;
import com.ambulancepro.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

/** « Saisir une demande de transport » (sequence 1, first part): non urgent by an operator, urgent by planning. */
@Service
@Transactional
public class DemandeService {

    private final DemandeTransportRepository demandes;
    private final EtablissementSanteRepository etablissements;
    private final DemandeCreationRepository demandesCreation;
    private final PatientRepository patients;
    private final AppareillageMedicalRepository appareillages;

    public DemandeService(DemandeTransportRepository demandes, EtablissementSanteRepository etablissements,
                          DemandeCreationRepository demandesCreation, PatientRepository patients,
                          AppareillageMedicalRepository appareillages) {
        this.demandes = demandes;
        this.etablissements = etablissements;
        this.demandesCreation = demandesCreation;
        this.patients = patients;
        this.appareillages = appareillages;
    }

    public DemandeTransport saisirNonUrgente(DemandeForm f, Operateur op) {
        EtablissementSante e = f.isNouvelEtablissement() ? creerEtablissement(f, op) : etablissementConnu(f);
        DemandeTransport d = DemandeTransport.nonUrgente(op, e, patient(f), f.getDateHeurePrevue(),
                depart(f), arrivee(f), condition(f));
        return enregistrer(d);
    }

    public DemandeTransport saisirUrgente(DemandeForm f, ServicePlanning sp) {
        if (f.isNouvelEtablissement()) {
            throw new RegleMetierException("Pour une urgence, choisissez un établissement existant.");
        }
        DemandeTransport d = DemandeTransport.urgente(sp, etablissementConnu(f), patient(f), f.getDateHeurePrevue(),
                depart(f), arrivee(f), condition(f));
        return enregistrer(d);
    }

    private DemandeTransport enregistrer(DemandeTransport d) {
        demandes.save(d);
        d.attribuerNumero(String.format("DT-%d-%05d", Year.now().getValue(), d.getId()));
        return d;
    }

    private EtablissementSante etablissementConnu(DemandeForm f) {
        EtablissementSante e = etablissements.findById(f.getEtablissementId())
                .orElseThrow(() -> new RegleMetierException("Établissement introuvable."));
        if (e.getStatut() == StatutEtablissement.REFUSE) {
            throw new RegleMetierException("L'établissement " + e.getNom() + " a été refusé par la facturation.");
        }
        return e;
    }

    /** Unknown establishment: the operator creates it « à valider »; the request goes on without waiting. */
    private EtablissementSante creerEtablissement(DemandeForm f, Operateur op) {
        String ref = trim(f.getNouvelEtabReference());
        if (ref == null || trim(f.getNouvelEtabNom()) == null || trim(f.getNouvelEtabRue()) == null
                || trim(f.getNouvelEtabVille()) == null || trim(f.getNouvelEtabCodePostal()) == null) {
            throw new RegleMetierException("Choisissez un établissement ou renseignez référence, nom et adresse "
                    + "du nouvel établissement.");
        }
        if (etablissements.existsByReference(ref)) {
            throw new RegleMetierException("La référence " + ref + " existe déjà : choisissez-la dans la liste.");
        }
        EtablissementSante e = EtablissementSante.creerParOperateur(ref, f.getNouvelEtabNom().trim(),
                trim(f.getNouvelEtabEmail()), trim(f.getNouvelEtabTelephone()),
                new Adresse(f.getNouvelEtabRue(), f.getNouvelEtabVille(), f.getNouvelEtabCodePostal()), op);
        etablissements.save(e);
        demandesCreation.save(new DemandeCreation(e, op));
        return e;
    }

    private Patient patient(DemandeForm f) {
        Adresse domicile = new Adresse(f.getPatientRue(), f.getPatientVille(), f.getPatientCodePostal());
        Patient p = patients.findFirstByNomIgnoreCaseAndPrenomIgnoreCase(f.getPatientNom().trim(),
                        f.getPatientPrenom().trim())
                .orElseGet(() -> new Patient(f.getPatientNom().trim(), f.getPatientPrenom().trim(),
                        trim(f.getPatientTelephone()), domicile));
        if (p.getId() != null) {
            p.modifier(p.getNom(), p.getPrenom(), domicile);
        }
        return patients.save(p);
    }

    private ConditionTransport condition(DemandeForm f) {
        ConditionTransport c = new ConditionTransport(f.getPosition());
        appareillages.findAllById(f.getAppareillageIds()).forEach(c::ajouterAppareillage);
        return c;
    }

    private Adresse depart(DemandeForm f) {
        return new Adresse(f.getDepartRue(), f.getDepartVille(), f.getDepartCodePostal());
    }

    private Adresse arrivee(DemandeForm f) {
        return new Adresse(f.getArriveeRue(), f.getArriveeVille(), f.getArriveeCodePostal());
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
