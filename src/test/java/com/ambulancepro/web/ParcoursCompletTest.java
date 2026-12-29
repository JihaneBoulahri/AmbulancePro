package com.ambulancepro.web;

import com.ambulancepro.config.DonneesDemo;
import com.ambulancepro.domain.DemandeTransport;
import com.ambulancepro.domain.Facture;
import com.ambulancepro.domain.StatutDemande;
import com.ambulancepro.domain.StatutFacture;
import com.ambulancepro.domain.StatutTransport;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.domain.Vehicule;
import com.ambulancepro.repository.AppareillageMedicalRepository;
import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.repository.EtablissementSanteRepository;
import com.ambulancepro.repository.FactureRepository;
import com.ambulancepro.repository.MessageEnvoyeRepository;
import com.ambulancepro.repository.UtilisateurRepository;
import com.ambulancepro.service.PlanningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The whole conception, from the operator's request to the invoice sent, through the web layer. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ParcoursCompletTest {

    @Autowired MockMvc mvc;
    @Autowired DemandeTransportRepository demandes;
    @Autowired EtablissementSanteRepository etablissements;
    @Autowired AppareillageMedicalRepository appareillages;
    @Autowired FactureRepository factures;
    @Autowired MessageEnvoyeRepository messages;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired PlanningService planning;

    @Test
    void unVisiteurEstRenvoyeVersLaConnexion() throws Exception {
        mvc.perform(get("/planning")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    @Test
    void chaqueRoleNAccedeQuASesEcrans() throws Exception {
        mvc.perform(get("/planning").with(user("operateur").roles("OPERATEUR"))).andExpect(status().isForbidden());
        mvc.perform(get("/facturation").with(user("chauffeur").roles("CHAUFFEUR"))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/comptes").with(user("planning").roles("PLANNING"))).andExpect(status().isForbidden());
        mvc.perform(get("/operateur").with(user("operateur").roles("OPERATEUR"))).andExpect(status().isOk());
    }

    @Test
    void connexionReussieOuvreUneSession_troisEchecsBloquentLeCompte() throws Exception {
        mvc.perform(formLogin("/connexion").userParameter("login").passwordParam("motDePasse")
                        .user("planning").password(DonneesDemo.MOT_DE_PASSE_DEMO))
                .andExpect(redirectedUrl("/"));

        for (int i = 0; i < 3; i++) {
            mvc.perform(formLogin("/connexion").userParameter("login").passwordParam("motDePasse")
                    .user("chauffeur2").password("mauvais")).andExpect(redirectedUrl("/connexion?erreur"));
        }
        assertThat(utilisateurs.findByLogin("chauffeur2").orElseThrow().isActif()).isFalse();
        mvc.perform(formLogin("/connexion").userParameter("login").passwordParam("motDePasse")
                        .user("chauffeur2").password(DonneesDemo.MOT_DE_PASSE_DEMO))
                .andExpect(redirectedUrl("/connexion?bloque"));
    }

    @Test
    void parcoursDeLaDemandeJusquALaFactureTransmise() throws Exception {
        long messagesAvant = messages.count();
        Long chu = etablissements.findByReference("CHU-IBNROCHD").orElseThrow().getId();
        Long o2 = appareillages.findAll().stream().filter(a -> a.getCode().equals("O2")).findFirst().orElseThrow().getId();
        String quand = LocalDateTime.now().plusDays(5).truncatedTo(ChronoUnit.HOURS)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // 1. Operator enters a non-urgent request
        mvc.perform(post("/operateur/demandes/nouvelle").with(csrf()).with(user("operateur").roles("OPERATEUR"))
                        .param("etablissementId", chu.toString()).param("dateHeurePrevue", quand)
                        .param("patientNom", "Test").param("patientPrenom", "Parcours")
                        .param("patientRue", "1 rue A").param("patientVille", "Casablanca").param("patientCodePostal", "20000")
                        .param("departRue", "1 rue A").param("departVille", "Casablanca").param("departCodePostal", "20000")
                        .param("arriveeRue", "1 rue des Hôpitaux").param("arriveeVille", "Casablanca").param("arriveeCodePostal", "20360")
                        .param("position", "ALLONGE").param("appareillageIds", o2.toString()))
                .andExpect(redirectedUrl("/operateur"));
        DemandeTransport d = demandes.findAll().stream()
                .filter(x -> x.getPatient().getNom().equals("Test")).findFirst().orElseThrow();
        assertThat(d.getStatut()).isEqualTo(StatutDemande.ENREGISTREE);

        // 2. Planning assigns a compatible vehicle and two drivers; confirmation is sent
        mvc.perform(get("/planning/demandes/" + d.getId()).with(user("planning").roles("PLANNING")))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("AMB-")));
        Vehicule v = planning.vehiculesCompatibles(d).get(0);
        var chauffeurs = planning.chauffeursCompatibles(d, v);
        Long principal = utilisateurs.findByLogin("chauffeur").orElseThrow().getEmploye().getId();
        Long horsTransport = utilisateurs.findByLogin("chauffeur3").orElseThrow().getEmploye().getId();
        Long remplacant = chauffeurs.stream().map(c -> c.getId())
                .filter(id -> !id.equals(principal) && !id.equals(horsTransport)).findFirst().orElseThrow();
        mvc.perform(post("/planning/demandes/" + d.getId() + "/affecter").with(csrf()).with(user("planning").roles("PLANNING"))
                        .param("vehiculeId", v.getId().toString())
                        .param("principalId", principal.toString()).param("remplacantId", remplacant.toString()))
                .andExpect(redirectedUrl("/planning/demandes/" + d.getId()));
        assertThat(d.getStatut()).isEqualTo(StatutDemande.CONFIRMEE);
        Transport t = d.getTransport();
        assertThat(messages.count()).isEqualTo(messagesAvant + 1);

        // 3. A driver who is not assigned cannot start it; the main driver starts and ends it
        mvc.perform(post("/chauffeur/transports/" + t.getId() + "/debut").with(csrf())
                        .with(user("chauffeur3").roles("CHAUFFEUR")).header("Referer", "/chauffeur"))
                .andExpect(redirectedUrl("/chauffeur"));
        assertThat(t.getStatut()).isEqualTo(StatutTransport.PLANIFIE);
        for (String etape : new String[]{"debut", "fin"}) {
            mvc.perform(post("/chauffeur/transports/" + t.getId() + "/" + etape).with(csrf())
                    .with(user("chauffeur").roles("CHAUFFEUR"))).andExpect(redirectedUrl("/chauffeur"));
        }
        mvc.perform(post("/chauffeur/transports/" + t.getId() + "/infos").with(csrf())
                .with(user("chauffeur").roles("CHAUFFEUR")).param("retard", "12").param("commentaires", "Bouchons"))
                .andExpect(redirectedUrl("/chauffeur"));
        assertThat(t.getStatut()).isEqualTo(StatutTransport.TERMINE);
        assertThat(t.getRetardMinutes()).isEqualTo(12);

        // 4. Billing: generate (with the 2 demo transports), check, validate, send
        mvc.perform(post("/facturation/etablissements/" + chu + "/generer").with(csrf())
                .with(user("facturation").roles("FACTURATION"))).andExpect(status().is3xxRedirection());
        Facture f = factures.findAll().get(0);
        assertThat(f.getTransports()).hasSize(3);
        for (String etape : new String[]{"controler", "valider", "transmettre"}) {
            mvc.perform(post("/facturation/factures/" + f.getId() + "/" + etape).with(csrf())
                    .with(user("facturation").roles("FACTURATION")))
                    .andExpect(redirectedUrl("/facturation/factures/" + f.getId()));
        }
        assertThat(f.getStatut()).isEqualTo(StatutFacture.ENVOYEE);
        assertThat(f.getTransports()).allMatch(x -> x.getStatut() == StatutTransport.FACTURE);
        assertThat(messages.count()).isEqualTo(messagesAvant + 2);
    }
}
