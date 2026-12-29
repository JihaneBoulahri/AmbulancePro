-- =====================================================================
--  AmbulancePro — schéma de la base de données (MySQL 8 / MariaDB 10.6+)
--  Une table par classe du diagramme de classes.
--  Exécuté automatiquement au démarrage de l'application (sans risque :
--  « IF NOT EXISTS »). On peut aussi le lancer à la main :
--      mariadb -u ambulancepro -p ambulancepro < schema.sql
-- =====================================================================

-- ---------------------------------------------------------------------
--  Référentiels
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS adresse (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    rue          VARCHAR(255),
    ville        VARCHAR(255),
    code_postal  VARCHAR(255),
    CONSTRAINT pk_adresse PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS permis (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    categorie  VARCHAR(255),
    libelle    VARCHAR(255),
    CONSTRAINT pk_permis PRIMARY KEY (id),
    CONSTRAINT uk_permis_categorie UNIQUE (categorie)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS appareillage_medical (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    code     VARCHAR(255),
    libelle  VARCHAR(255),
    CONSTRAINT pk_appareillage_medical PRIMARY KEY (id),
    CONSTRAINT uk_appareillage_code UNIQUE (code)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS entreprise_partenaire (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nom        VARCHAR(255),
    contact    VARCHAR(255),
    email      VARCHAR(255),
    telephone  VARCHAR(255),
    CONSTRAINT pk_entreprise_partenaire PRIMARY KEY (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Personnel : Employe (abstraite) et ses sous-classes (héritage JOINED :
--  une table par sous-classe, même id que la ligne d'employe)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employe (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    matricule  VARCHAR(255),
    nom        VARCHAR(255),
    prenom     VARCHAR(255),
    email      VARCHAR(255),
    telephone  VARCHAR(255),
    CONSTRAINT pk_employe PRIMARY KEY (id),
    CONSTRAINT uk_employe_matricule UNIQUE (matricule)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS operateur (
    id  BIGINT NOT NULL,
    CONSTRAINT pk_operateur PRIMARY KEY (id),
    CONSTRAINT fk_operateur_employe FOREIGN KEY (id) REFERENCES employe (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS service_planning (
    id  BIGINT NOT NULL,
    CONSTRAINT pk_service_planning PRIMARY KEY (id),
    CONSTRAINT fk_service_planning_employe FOREIGN KEY (id) REFERENCES employe (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS service_facturation (
    id  BIGINT NOT NULL,
    CONSTRAINT pk_service_facturation PRIMARY KEY (id),
    CONSTRAINT fk_service_facturation_employe FOREIGN KEY (id) REFERENCES employe (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS chauffeur (
    id                BIGINT       NOT NULL,
    telephone_mobile  VARCHAR(255),
    CONSTRAINT pk_chauffeur PRIMARY KEY (id),
    CONSTRAINT fk_chauffeur_employe FOREIGN KEY (id) REFERENCES employe (id)
) ENGINE = InnoDB;

-- Chauffeur 0..* — possède — 1..* Permis
CREATE TABLE IF NOT EXISTS chauffeur_permis (
    chauffeur_id  BIGINT NOT NULL,
    permis_id     BIGINT NOT NULL,
    CONSTRAINT pk_chauffeur_permis PRIMARY KEY (chauffeur_id, permis_id),
    CONSTRAINT fk_chauffeur_permis_chauffeur FOREIGN KEY (chauffeur_id) REFERENCES chauffeur (id),
    CONSTRAINT fk_chauffeur_permis_permis FOREIGN KEY (permis_id) REFERENCES permis (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Authentification : Utilisateur, Role, Session
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS role (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    code     ENUM ('ADMIN','CHAUFFEUR','FACTURATION','OPERATEUR','PLANNING'),
    libelle  VARCHAR(255),
    CONSTRAINT pk_role PRIMARY KEY (id),
    CONSTRAINT uk_role_code UNIQUE (code)
) ENGINE = InnoDB;

-- Employe 1 — compte — 0..1 Utilisateur ; mot de passe stocké haché (BCrypt)
CREATE TABLE IF NOT EXISTS utilisateur (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    login                VARCHAR(255) NOT NULL,
    mot_de_passe_hash    VARCHAR(255) NOT NULL,
    actif                BIT          NOT NULL,
    nb_echecs_connexion  INTEGER      NOT NULL,
    derniere_connexion   DATETIME(6),
    employe_id           BIGINT       NOT NULL,
    CONSTRAINT pk_utilisateur PRIMARY KEY (id),
    CONSTRAINT uk_utilisateur_login UNIQUE (login),
    CONSTRAINT uk_utilisateur_employe UNIQUE (employe_id),
    CONSTRAINT fk_utilisateur_employe FOREIGN KEY (employe_id) REFERENCES employe (id)
) ENGINE = InnoDB;

-- Utilisateur 0..* — possède — 1..* Role
CREATE TABLE IF NOT EXISTS utilisateur_roles (
    utilisateur_id  BIGINT NOT NULL,
    roles_id        BIGINT NOT NULL,
    CONSTRAINT pk_utilisateur_roles PRIMARY KEY (roles_id, utilisateur_id),
    CONSTRAINT fk_utilisateur_roles_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_utilisateur_roles_role FOREIGN KEY (roles_id) REFERENCES role (id)
) ENGINE = InnoDB;

-- Utilisateur 1 — ouvre — 0..* Session
CREATE TABLE IF NOT EXISTS session_utilisateur (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    jeton            VARCHAR(255) NOT NULL,
    date_debut       DATETIME(6),
    date_expiration  DATETIME(6),
    date_fin         DATETIME(6),
    adresse_ip       VARCHAR(255),
    utilisateur_id   BIGINT       NOT NULL,
    CONSTRAINT pk_session_utilisateur PRIMARY KEY (id),
    CONSTRAINT uk_session_jeton UNIQUE (jeton),
    CONSTRAINT fk_session_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Véhicules
-- ---------------------------------------------------------------------
-- TypeVehicule 0..* — exige — 1 Permis
CREATE TABLE IF NOT EXISTS type_vehicule (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    code              VARCHAR(255),
    libelle           VARCHAR(255),
    permis_requis_id  BIGINT       NOT NULL,
    CONSTRAINT pk_type_vehicule PRIMARY KEY (id),
    CONSTRAINT uk_type_vehicule_code UNIQUE (code),
    CONSTRAINT fk_type_vehicule_permis FOREIGN KEY (permis_requis_id) REFERENCES permis (id)
) ENGINE = InnoDB;

-- Vehicule 0..* — est de type — 1 TypeVehicule
CREATE TABLE IF NOT EXISTS vehicule (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    immatriculation  VARCHAR(255),
    en_service       BIT          NOT NULL,
    type_id          BIGINT       NOT NULL,
    CONSTRAINT pk_vehicule PRIMARY KEY (id),
    CONSTRAINT uk_vehicule_immatriculation UNIQUE (immatriculation),
    CONSTRAINT fk_vehicule_type FOREIGN KEY (type_id) REFERENCES type_vehicule (id)
) ENGINE = InnoDB;

-- positionsAcceptees : PositionTransport[1..*]
CREATE TABLE IF NOT EXISTS vehicule_positions_acceptees (
    vehicule_id         BIGINT NOT NULL,
    positions_acceptees ENUM ('ALLONGE','ASSIS'),
    CONSTRAINT fk_vehicule_positions_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule (id)
) ENGINE = InnoDB;

-- Vehicule 0..* — équipé de — 0..* AppareillageMedical
CREATE TABLE IF NOT EXISTS vehicule_appareillages (
    vehicule_id       BIGINT NOT NULL,
    appareillages_id  BIGINT NOT NULL,
    CONSTRAINT pk_vehicule_appareillages PRIMARY KEY (appareillages_id, vehicule_id),
    CONSTRAINT fk_vehicule_appareillages_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule (id),
    CONSTRAINT fk_vehicule_appareillages_appareillage FOREIGN KEY (appareillages_id) REFERENCES appareillage_medical (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Établissements de santé
-- ---------------------------------------------------------------------
-- créé par {xor} Operateur (statut A_VALIDER) / ServiceFacturation (statut VALIDE)
CREATE TABLE IF NOT EXISTS etablissement_sante (
    id                       BIGINT       NOT NULL AUTO_INCREMENT,
    reference                VARCHAR(255) NOT NULL,
    nom                      VARCHAR(255),
    email                    VARCHAR(255),
    telephone                VARCHAR(255),
    statut                   ENUM ('A_VALIDER','REFUSE','VALIDE'),
    adresse_id               BIGINT       NOT NULL,
    cree_par_id              BIGINT,
    cree_par_facturation_id  BIGINT,
    CONSTRAINT pk_etablissement_sante PRIMARY KEY (id),
    CONSTRAINT uk_etablissement_reference UNIQUE (reference),
    CONSTRAINT fk_etablissement_adresse FOREIGN KEY (adresse_id) REFERENCES adresse (id),
    CONSTRAINT fk_etablissement_operateur FOREIGN KEY (cree_par_id) REFERENCES operateur (id),
    CONSTRAINT fk_etablissement_facturation FOREIGN KEY (cree_par_facturation_id) REFERENCES service_facturation (id)
) ENGINE = InnoDB;

-- EtablissementSante 1 — fait l'objet de — 0..1 DemandeCreation
CREATE TABLE IF NOT EXISTS demande_creation (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    date_demande      DATE,
    date_validation   DATE,
    motif_refus       VARCHAR(255),
    statut            ENUM ('EN_ATTENTE','REFUSEE','VALIDEE'),
    etablissement_id  BIGINT       NOT NULL,
    demandee_par_id   BIGINT       NOT NULL,
    validee_par_id    BIGINT,
    CONSTRAINT pk_demande_creation PRIMARY KEY (id),
    CONSTRAINT uk_demande_creation_etablissement UNIQUE (etablissement_id),
    CONSTRAINT fk_demande_creation_etablissement FOREIGN KEY (etablissement_id) REFERENCES etablissement_sante (id),
    CONSTRAINT fk_demande_creation_operateur FOREIGN KEY (demandee_par_id) REFERENCES operateur (id),
    CONSTRAINT fk_demande_creation_facturation FOREIGN KEY (validee_par_id) REFERENCES service_facturation (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Demandes de transport
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS patient (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nom          VARCHAR(255),
    prenom       VARCHAR(255),
    telephone    VARCHAR(255),
    domicile_id  BIGINT       NOT NULL,
    CONSTRAINT pk_patient PRIMARY KEY (id),
    CONSTRAINT fk_patient_domicile FOREIGN KEY (domicile_id) REFERENCES adresse (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS condition_transport (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    position  ENUM ('ALLONGE','ASSIS'),
    CONSTRAINT pk_condition_transport PRIMARY KEY (id)
) ENGINE = InnoDB;

-- ConditionTransport 0..* — requiert — 0..* AppareillageMedical
CREATE TABLE IF NOT EXISTS condition_transport_appareillages (
    condition_transport_id  BIGINT NOT NULL,
    appareillages_id        BIGINT NOT NULL,
    CONSTRAINT pk_condition_appareillages PRIMARY KEY (appareillages_id, condition_transport_id),
    CONSTRAINT fk_condition_appareillages_condition FOREIGN KEY (condition_transport_id) REFERENCES condition_transport (id),
    CONSTRAINT fk_condition_appareillages_appareillage FOREIGN KEY (appareillages_id) REFERENCES appareillage_medical (id)
) ENGINE = InnoDB;

-- saisie par {xor} Operateur (non urgent) / ServicePlanning (urgent)
CREATE TABLE IF NOT EXISTS demande_transport (
    id                       BIGINT       NOT NULL AUTO_INCREMENT,
    numero                   VARCHAR(255),
    date_saisie              DATETIME(6),
    date_heure_prevue        DATETIME(6),
    urgent                   BIT          NOT NULL,
    statut                   ENUM ('CONFIRMEE','ENREGISTREE','EN_COURS_DE_TRAITEMENT','TRAITEE','TRANSMISE_PARTENAIRE'),
    etablissement_id         BIGINT       NOT NULL,
    patient_id               BIGINT       NOT NULL,
    depart_id                BIGINT       NOT NULL,
    arrivee_id               BIGINT       NOT NULL,
    condition_id             BIGINT       NOT NULL,
    saisie_par_operateur_id  BIGINT,
    saisie_par_planning_id   BIGINT,
    traitee_par_id           BIGINT,
    CONSTRAINT pk_demande_transport PRIMARY KEY (id),
    CONSTRAINT uk_demande_numero UNIQUE (numero),
    CONSTRAINT uk_demande_condition UNIQUE (condition_id),
    CONSTRAINT fk_demande_etablissement FOREIGN KEY (etablissement_id) REFERENCES etablissement_sante (id),
    CONSTRAINT fk_demande_patient FOREIGN KEY (patient_id) REFERENCES patient (id),
    CONSTRAINT fk_demande_depart FOREIGN KEY (depart_id) REFERENCES adresse (id),
    CONSTRAINT fk_demande_arrivee FOREIGN KEY (arrivee_id) REFERENCES adresse (id),
    CONSTRAINT fk_demande_condition FOREIGN KEY (condition_id) REFERENCES condition_transport (id),
    CONSTRAINT fk_demande_operateur FOREIGN KEY (saisie_par_operateur_id) REFERENCES operateur (id),
    CONSTRAINT fk_demande_planning_saisie FOREIGN KEY (saisie_par_planning_id) REFERENCES service_planning (id),
    CONSTRAINT fk_demande_planning_traitement FOREIGN KEY (traitee_par_id) REFERENCES service_planning (id)
) ENGINE = InnoDB;

-- Classe d'association DemandeTransport 0..* — transmise à — 0..1 EntreprisePartenaire
CREATE TABLE IF NOT EXISTS transmission (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    date_transmission  DATETIME(6),
    motif              VARCHAR(255),
    demande_id         BIGINT       NOT NULL,
    partenaire_id      BIGINT       NOT NULL,
    CONSTRAINT pk_transmission PRIMARY KEY (id),
    CONSTRAINT uk_transmission_demande UNIQUE (demande_id),
    CONSTRAINT fk_transmission_demande FOREIGN KEY (demande_id) REFERENCES demande_transport (id),
    CONSTRAINT fk_transmission_partenaire FOREIGN KEY (partenaire_id) REFERENCES entreprise_partenaire (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Facturation et transports
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS facture (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    numero            VARCHAR(255),
    date              DATE,
    montant_total     DECIMAL(38, 2),
    statut            ENUM ('CONTROLEE','ENVOYEE','GENEREE','REJETEE','VALIDEE'),
    motif_rejet       VARCHAR(255),
    etablissement_id  BIGINT         NOT NULL,
    genere_par_id     BIGINT         NOT NULL,
    CONSTRAINT pk_facture PRIMARY KEY (id),
    CONSTRAINT uk_facture_numero UNIQUE (numero),
    CONSTRAINT fk_facture_etablissement FOREIGN KEY (etablissement_id) REFERENCES etablissement_sante (id),
    CONSTRAINT fk_facture_facturation FOREIGN KEY (genere_par_id) REFERENCES service_facturation (id)
) ENGINE = InnoDB;

-- DemandeTransport 1 — donne lieu à — 0..1 Transport ; Facture 0..1 — regroupe — 1..* Transport
CREATE TABLE IF NOT EXISTS transport (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    date_heure_debut  DATETIME(6),
    date_heure_fin    DATETIME(6),
    retard_minutes    INTEGER,
    commentaires      VARCHAR(255),
    montant           DECIMAL(38, 2),
    statut            ENUM ('EN_COURS','FACTURE','PLANIFIE','TERMINE'),
    demande_id        BIGINT         NOT NULL,
    vehicule_id       BIGINT         NOT NULL,
    principal_id      BIGINT         NOT NULL,
    remplacant_id     BIGINT         NOT NULL,
    facture_id        BIGINT,
    CONSTRAINT pk_transport PRIMARY KEY (id),
    CONSTRAINT uk_transport_demande UNIQUE (demande_id),
    CONSTRAINT fk_transport_demande FOREIGN KEY (demande_id) REFERENCES demande_transport (id),
    CONSTRAINT fk_transport_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule (id),
    CONSTRAINT fk_transport_principal FOREIGN KEY (principal_id) REFERENCES chauffeur (id),
    CONSTRAINT fk_transport_remplacant FOREIGN KEY (remplacant_id) REFERENCES chauffeur (id),
    CONSTRAINT fk_transport_facture FOREIGN KEY (facture_id) REFERENCES facture (id),
    -- {principal ≠ remplaçant}, aussi vérifié par l'application
    CONSTRAINT ck_transport_chauffeurs_differents CHECK (principal_id <> remplacant_id)
) ENGINE = InnoDB;

-- Boîte d'envoi de la Messagerie (confirmations, transmissions, factures)
CREATE TABLE IF NOT EXISTS message_envoye (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    destinataire  VARCHAR(255),
    sujet         VARCHAR(255),
    contenu       VARCHAR(4000),
    date_envoi    DATETIME(6),
    CONSTRAINT pk_message_envoye PRIMARY KEY (id)
) ENGINE = InnoDB;
