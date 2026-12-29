# AmbulancePro

Web application for **AmbulancePro**, a patient transport company. It plans and tracks transports, from the health establishment's request to the electronic invoice. It implements the conception in [`../conception_auth`](../conception_auth): use cases, class diagram, sequence and state diagrams, with authentication.

Stack: Java 21 · Spring Boot 3.5 · Spring Security · Spring Data JPA · Thymeleaf · MySQL / MariaDB.

## Run it

### 1. Install the database server (once)

On Debian/Ubuntu, MariaDB is the packaged, MySQL-compatible server:

```bash
sudo apt install -y mariadb-server
```

### 2. Create the database and its user (once)

```bash
sudo mariadb < database/01_creer_base.sql
```

This creates the `ambulancepro` database and a user of the same name. The connection settings can be overridden with `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.

### 3. Start the app

```bash
mvn spring-boot:run
```

Then open <http://localhost:8080>. At startup the app creates the 28 tables from [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) if they don't exist yet, and loads the demo data on an empty database. See [`database/README.md`](database/README.md) to reset or browse the data.

Run the tests (domain rules plus full flows through the web layer). They use an in-memory database, so they don't need MariaDB:

```bash
mvn test
```

## Demo accounts

Every demo account uses the password **`Ambulance#2026`**. It is for local testing only; change it before any real use (admin › *Comptes et rôles* › *Nouveau mot de passe*).

| Login | Actor | What to try |
|---|---|---|
| `operateur` | Opérateur (Sara Benali) | Saisir une demande non urgente, including for an unknown establishment |
| `planning` | Service planning (Karim El Idrissi) | Traiter les demandes, saisir une urgence, transmettre à un partenaire |
| `chauffeur` | Chauffeur (Omar Amrani, permis B) | Déclarer début / fin d'un transport, saisir retard et commentaires |
| `chauffeur2`, `chauffeur3` | Other drivers (Hamza Berrada B; Imane Chraibi B + C1) | |
| `facturation` | Service facturation (Nadia Tazi) | Facturer le CHU, valider la Clinique Oasis créée par l'opérateur |
| `admin` | Administrateur | Comptes et rôles, débloquer un compte, journal des sessions |

Three wrong passwords in a row lock an account. The admin unlocks it.

## From the conception to the code

| Conception | Code |
|---|---|
| Class diagram | `domain/` — one JPA entity per class, one table per class in `db/schema.sql`. Associations and multiplicities are mapped one to one (`@ManyToOne`, `@ManyToMany`…). The composition `DemandeTransport ◆— ConditionTransport` uses `cascade = ALL, orphanRemoval = true`. `Employe` uses `JOINED` inheritance. |
| Constraints `{principal ≠ remplaçant}`, `{permis requis}` | Checked in the `Transport` constructor |
| State diagrams | State methods on the entities (`demarrerTraitement`, `marquerTraitee`, `demarrer`, `terminer`, `controler`, `valider`, `rejeter`, `transmettre`…). An action in the wrong state throws `RegleMetierException`, which the page shows as a red message. |
| Sequence diagrams | Boundary = Thymeleaf page, control = `web/*Controller` + `service/*Service`, entity = `domain/`. `Messagerie` = `MessagerieService` (outbox visible under *Messages envoyés*). |
| Authentication (use case « S'authentifier », sequence `diagramme_auth`, session state diagram) | `security/`: Spring Security form login on `Utilisateur`, roles mapped to URL areas, lock after 3 failures (`TentativesConnexionListener`), one `Session` row opened on login and closed on logout or expiry |

### Use cases → screens

| Use case | Screen |
|---|---|
| Saisir demande non urgente (+ «extend» Créer un établissement) | `/operateur/demandes/nouvelle` |
| Saisir demande de transport urgent | `/planning/urgence` |
| Traiter une demande (rechercher / affecter véhicule et chauffeurs, vérifier permis, envoyer confirmation) | `/planning/demandes/{id}` |
| Transmettre demande à entreprise partenaire («extend») | same page, *Affectation impossible ?* |
| Déclarer le début / la fin du transport, saisir les informations | `/chauffeur` |
| Sélectionner un établissement, générer, contrôler, valider, transmettre la facture | `/facturation` |
| Valider la création d'un établissement | `/facturation/etablissements` |
| S'authentifier / se déconnecter | `/connexion`, *Se déconnecter* button |

## Business rules worth knowing

- **Vehicle search.** A vehicle is proposed if it is in service, accepts the position (seated or lying), carries every requested medical device, and has no other transport within ±2 h.
- **Driver search.** A driver is proposed if they hold the permit required by the vehicle's type and have no other transport within ±2 h.
- **Price.** €45 seated or €75 lying, plus €15 per medical device, plus 30 % for an emergency (`TarifService`). The price is fixed when the transport is planned.
- **Invoice.** An invoice groups every *terminé*, unbilled transport of one establishment. A rejected invoice releases its transports so they can be billed again. A sent invoice moves them to *facturé*.
- **Unknown establishment.** An establishment created by an operator is *à valider*. Requests can be entered for it right away, as the cahier des charges allows. If billing refuses it, no new request can use it.
