package com.ambulancepro.config;

import com.ambulancepro.domain.Adresse;
import com.ambulancepro.domain.AppareillageMedical;
import com.ambulancepro.domain.Chauffeur;
import com.ambulancepro.domain.CodeRole;
import com.ambulancepro.domain.ConditionTransport;
import com.ambulancepro.domain.DemandeCreation;
import com.ambulancepro.domain.DemandeTransport;
import com.ambulancepro.domain.Employe;
import com.ambulancepro.domain.EntreprisePartenaire;
import com.ambulancepro.domain.EtablissementSante;
import com.ambulancepro.domain.Operateur;
import com.ambulancepro.domain.Patient;
import com.ambulancepro.domain.Permis;
import com.ambulancepro.domain.PositionTransport;
import com.ambulancepro.domain.Role;
import com.ambulancepro.domain.ServiceFacturation;
import com.ambulancepro.domain.ServicePlanning;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.domain.TypeVehicule;
import com.ambulancepro.domain.Utilisateur;
import com.ambulancepro.domain.Vehicule;
import com.ambulancepro.repository.AppareillageMedicalRepository;
import com.ambulancepro.repository.DemandeCreationRepository;
import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.repository.EmployeRepository;
import com.ambulancepro.repository.EntreprisePartenaireRepository;
import com.ambulancepro.repository.EtablissementSanteRepository;
import com.ambulancepro.repository.PatientRepository;
import com.ambulancepro.repository.PermisRepository;
import com.ambulancepro.repository.RoleRepository;
import com.ambulancepro.repository.TransportRepository;
import com.ambulancepro.repository.TypeVehiculeRepository;
import com.ambulancepro.repository.UtilisateurRepository;
import com.ambulancepro.repository.VehiculeRepository;
import com.ambulancepro.service.TarifService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Demo data loaded once, on an empty database: reference data, one account per role
 * and a few transport requests at every stage. Accounts are listed in the README.
 */
@Component
@ConditionalOnProperty(name = "ambulancepro.donnees-demo", havingValue = "true")
public class DonneesDemo implements ApplicationRunner {

    /** Password of every demo account — for local testing only, change it before any real use. */
    public static final String MOT_DE_PASSE_DEMO = "Ambulance#2026";

    private static final Logger log = LoggerFactory.getLogger(DonneesDemo.class);

    private final RoleRepository roles;
    private final PermisRepository permis;
    private final TypeVehiculeRepository types;
    private final AppareillageMedicalRepository appareillages;
    private final VehiculeRepository vehicules;
    private final EmployeRepository employes;
    private final UtilisateurRepository utilisateurs;
    private final EtablissementSanteRepository etablissements;
    private final DemandeCreationRepository demandesCreation;
    private final EntreprisePartenaireRepository partenaires;
    private final PatientRepository patients;
    private final DemandeTransportRepository demandes;
    private final TransportRepository transports;
    private final TarifService tarifs;
    private final PasswordEncoder encoder;

    public DonneesDemo(RoleRepository roles, PermisRepository permis, TypeVehiculeRepository types,
                       AppareillageMedicalRepository appareillages, VehiculeRepository vehicules,
                       EmployeRepository employes, UtilisateurRepository utilisateurs,
                       EtablissementSanteRepository etablissements, DemandeCreationRepository demandesCreation,
                       EntreprisePartenaireRepository partenaires, PatientRepository patients,
                       DemandeTransportRepository demandes, TransportRepository transports, TarifService tarifs,
                       PasswordEncoder encoder) {
        this.roles = roles;
        this.permis = permis;
        this.types = types;
        this.appareillages = appareillages;
        this.vehicules = vehicules;
        this.employes = employes;
        this.utilisateurs = utilisateurs;
        this.etablissements = etablissements;
        this.demandesCreation = demandesCreation;
        this.partenaires = partenaires;
        this.patients = patients;
        this.demandes = demandes;
        this.transports = transports;
        this.tarifs = tarifs;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (roles.count() > 0) {
            return;
        }
        Map<CodeRole, Role> r = new java.util.EnumMap<>(CodeRole.class);
        for (CodeRole c : CodeRole.values()) {
            r.put(c, roles.save(new Role(c)));
        }

        // ---- reference data
        Permis b = permis.save(new Permis("B", "Véhicule léger"));
        Permis c1 = permis.save(new Permis("C1", "Poids lourd léger (3,5 à 7,5 t)"));
        TypeVehicule vsl = types.save(new TypeVehicule("VSL", "Véhicule sanitaire léger", b));
        TypeVehicule amb = types.save(new TypeVehicule("AMB", "Ambulance", b));
        TypeVehicule lourd = types.save(new TypeVehicule("ASSU", "Ambulance de secours lourde", c1));

        AppareillageMedical o2 = appareillages.save(new AppareillageMedical("O2", "Oxygène"));
        AppareillageMedical scope = appareillages.save(new AppareillageMedical("SCOPE", "Moniteur cardiaque"));
        AppareillageMedical aspi = appareillages.save(new AppareillageMedical("ASPI", "Aspirateur de mucosités"));
        AppareillageMedical pse = appareillages.save(new AppareillageMedical("PSE", "Pousse-seringue électrique"));
        AppareillageMedical fauteuil = appareillages.save(new AppareillageMedical("FAUT", "Fauteuil roulant"));

        Set<PositionTransport> assis = EnumSet.of(PositionTransport.ASSIS);
        Set<PositionTransport> tout = EnumSet.allOf(PositionTransport.class);
        vehicule("VSL-101-MA", vsl, assis, fauteuil);
        vehicule("VSL-102-MA", vsl, assis, fauteuil);
        vehicule("VSL-103-MA", vsl, assis);
        Vehicule amb1 = vehicule("AMB-201-MA", amb, tout, o2, aspi);
        vehicule("AMB-202-MA", amb, tout, o2, aspi, fauteuil);
        vehicule("AMB-203-MA", amb, tout, o2);
        vehicule("ASU-301-MA", lourd, tout, o2, scope, aspi, pse);
        vehicule("ASU-302-MA", lourd, tout, o2, scope, aspi, pse);

        // ---- staff and accounts (one per role, plus extra drivers)
        Operateur op = employes.save(new Operateur("OP-001", "Benali", "Sara", "s.benali@ambulancepro.ma", "0522000101"));
        ServicePlanning sp = employes.save(new ServicePlanning("PL-001", "El Idrissi", "Karim", "k.elidrissi@ambulancepro.ma", "0522000102"));
        ServiceFacturation sf = employes.save(new ServiceFacturation("FA-001", "Tazi", "Nadia", "n.tazi@ambulancepro.ma", "0522000103"));
        Operateur adminEmp = employes.save(new Operateur("AD-001", "Alaoui", "Youssef", "y.alaoui@ambulancepro.ma", "0522000100"));
        Chauffeur ch1 = chauffeur("CH-001", "Amrani", "Omar", b);
        Chauffeur ch2 = chauffeur("CH-002", "Berrada", "Hamza", b);
        Chauffeur ch3 = chauffeur("CH-003", "Chraibi", "Imane", b, c1);
        chauffeur("CH-004", "Fassi", "Mehdi", b, c1);
        chauffeur("CH-005", "Ghazali", "Rachid", b);

        compte("operateur", op, r.get(CodeRole.OPERATEUR));
        compte("planning", sp, r.get(CodeRole.PLANNING));
        compte("facturation", sf, r.get(CodeRole.FACTURATION));
        compte("admin", adminEmp, r.get(CodeRole.ADMIN));
        compte("chauffeur", ch1, r.get(CodeRole.CHAUFFEUR));
        compte("chauffeur2", ch2, r.get(CodeRole.CHAUFFEUR));
        compte("chauffeur3", ch3, r.get(CodeRole.CHAUFFEUR));

        // ---- establishments and partners
        EtablissementSante chu = etablissements.save(EtablissementSante.creerParFacturation("CHU-IBNROCHD",
                "CHU Ibn Rochd", "admissions@chu-ibnrochd.ma", "0522480000",
                new Adresse("1 rue des Hôpitaux", "Casablanca", "20360"), sf));
        EtablissementSante clinique = etablissements.save(EtablissementSante.creerParFacturation("CLI-ANFA",
                "Clinique Anfa", "contact@clinique-anfa.ma", "0522360000",
                new Adresse("12 boulevard d'Anfa", "Casablanca", "20050"), sf));
        etablissements.save(EtablissementSante.creerParFacturation("CDS-MAARIF", "Centre de soins Maârif",
                "secretariat@cds-maarif.ma", "0522250000", new Adresse("45 rue Ibnou Mounir", "Casablanca", "20100"), sf));
        EtablissementSante nouveau = etablissements.save(EtablissementSante.creerParOperateur("CLI-OASIS",
                "Clinique Oasis", "accueil@clinique-oasis.ma", "0522990000",
                new Adresse("8 rue de l'Oasis", "Casablanca", "20410"), op));
        demandesCreation.save(new DemandeCreation(nouveau, op));

        partenaires.save(new EntreprisePartenaire("Atlas Ambulances", "Mme Zahra Kettani", "dispatch@atlas-ambulances.ma", "0522771122"));
        partenaires.save(new EntreprisePartenaire("Secours Express", "M. Ali Naciri", "planning@secours-express.ma", "0522883344"));

        // ---- transport requests at different stages
        Patient p1 = patient("Haddad", "Fatima", "0661000001", new Adresse("23 rue Allal Ben Abdellah", "Casablanca", "20000"));
        Patient p2 = patient("Ouazzani", "Ahmed", "0661000002", new Adresse("5 avenue Hassan II", "Casablanca", "20070"));
        Patient p3 = patient("Lahlou", "Khadija", "0661000003", new Adresse("17 rue de Fès", "Mohammedia", "28800"));
        Patient p4 = patient("Bennani", "Said", "0661000004", new Adresse("2 rue Moulay Youssef", "Casablanca", "20020"));

        LocalDate demain = LocalDate.now().plusDays(1);
        demande(DemandeTransport.nonUrgente(op, chu, p1, demain.atTime(9, 30), p1.getDomicile(),
                chu.getAdresse(), condition(PositionTransport.ASSIS, fauteuil)));
        demande(DemandeTransport.nonUrgente(op, clinique, p2, demain.atTime(14, 0), p2.getDomicile(),
                clinique.getAdresse(), condition(PositionTransport.ALLONGE, o2)));
        demande(DemandeTransport.nonUrgente(op, nouveau, p3, demain.plusDays(1).atTime(10, 15), p3.getDomicile(),
                nouveau.getAdresse(), condition(PositionTransport.ALLONGE, o2, scope)));

        // Planned for today, assigned to the « chauffeur » account
        DemandeTransport aujourdhui = demande(DemandeTransport.nonUrgente(op, chu, p4,
                LocalDateTime.now().plusHours(3).truncatedTo(ChronoUnit.HOURS),
                p4.getDomicile(), chu.getAdresse(), condition(PositionTransport.ALLONGE, o2)));
        planifier(aujourdhui, amb1, ch1, ch2, sp);

        // Two finished transports for the CHU, ready to be billed
        for (int i = 1; i <= 2; i++) {
            DemandeTransport d = demande(DemandeTransport.nonUrgente(op, chu, i == 1 ? p1 : p2,
                    LocalDate.now().minusDays(i).atTime(8 + i, 0), (i == 1 ? p1 : p2).getDomicile(),
                    chu.getAdresse(), condition(PositionTransport.ALLONGE, o2)));
            Transport t = planifier(d, amb1, ch1, ch2, sp);
            t.demarrer();
            t.terminer();
        }
        log.info("Données de démonstration créées : comptes {} (voir README)",
                List.of("operateur", "planning", "chauffeur", "chauffeur2", "chauffeur3", "facturation", "admin"));
    }

    private Vehicule vehicule(String immat, TypeVehicule type, Set<PositionTransport> positions,
                              AppareillageMedical... equipements) {
        Vehicule v = new Vehicule(immat, type, positions);
        for (AppareillageMedical a : equipements) {
            v.equiper(a);
        }
        return vehicules.save(v);
    }

    private Chauffeur chauffeur(String matricule, String nom, String prenom, Permis... ps) {
        Chauffeur c = new Chauffeur(matricule, nom, prenom,
                prenom.toLowerCase() + "." + nom.toLowerCase() + "@ambulancepro.ma", "06610" + matricule.substring(3));
        for (Permis p : ps) {
            c.ajouterPermis(p);
        }
        return employes.save(c);
    }

    private void compte(String login, Employe e, Role role) {
        Utilisateur u = new Utilisateur(login, encoder.encode(MOT_DE_PASSE_DEMO), e);
        u.ajouterRole(role);
        utilisateurs.save(u);
    }

    private Patient patient(String nom, String prenom, String tel, Adresse domicile) {
        return patients.save(new Patient(nom, prenom, tel, domicile));
    }

    private ConditionTransport condition(PositionTransport position, AppareillageMedical... equipements) {
        ConditionTransport c = new ConditionTransport(position);
        for (AppareillageMedical a : equipements) {
            c.ajouterAppareillage(a);
        }
        return c;
    }

    private DemandeTransport demande(DemandeTransport d) {
        demandes.save(d);
        d.attribuerNumero(String.format("DT-%d-%05d", Year.now().getValue(), d.getId()));
        return d;
    }

    private Transport planifier(DemandeTransport d, Vehicule v, Chauffeur principal, Chauffeur remplacant,
                                ServicePlanning sp) {
        d.demarrerTraitement(sp);
        Transport t = transports.save(new Transport(d, v, principal, remplacant, tarifs.montant(d)));
        d.marquerTraitee();
        d.marquerConfirmee();
        return t;
    }
}
