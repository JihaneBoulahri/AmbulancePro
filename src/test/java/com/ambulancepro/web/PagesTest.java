package com.ambulancepro.web;

import com.ambulancepro.repository.DemandeTransportRepository;
import com.ambulancepro.repository.EtablissementSanteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Every screen renders for its role (catches template errors). */
@SpringBootTest
@AutoConfigureMockMvc
class PagesTest {

    @Autowired MockMvc mvc;
    @Autowired DemandeTransportRepository demandes;
    @Autowired EtablissementSanteRepository etablissements;

    private void ok(String url, String login, String role) throws Exception {
        mvc.perform(get(url).with(user(login).roles(role))).andExpect(status().isOk());
    }

    @Test
    void toutesLesPagesSAffichent() throws Exception {
        ok("/connexion", "operateur", "OPERATEUR");
        ok("/", "operateur", "OPERATEUR");
        ok("/messages", "operateur", "OPERATEUR");
        ok("/operateur", "operateur", "OPERATEUR");
        ok("/operateur/demandes/nouvelle", "operateur", "OPERATEUR");
        ok("/", "planning", "PLANNING");
        ok("/planning", "planning", "PLANNING");
        ok("/planning/urgence", "planning", "PLANNING");
        ok("/planning/historique", "planning", "PLANNING");
        for (var d : demandes.findAll()) {
            ok("/planning/demandes/" + d.getId(), "planning", "PLANNING");
            var v = d.estATraiter() ? null : d.getTransport();
            if (v != null) {
                ok("/planning/demandes/" + d.getId() + "?vehicule=" + v.getVehicule().getId(), "planning", "PLANNING");
            }
        }
        ok("/", "chauffeur", "CHAUFFEUR");
        ok("/chauffeur", "chauffeur", "CHAUFFEUR");
        ok("/", "facturation", "FACTURATION");
        ok("/facturation", "facturation", "FACTURATION");
        ok("/facturation/etablissements", "facturation", "FACTURATION");
        for (var e : etablissements.findAll()) {
            ok("/facturation/etablissements/" + e.getId() + "/apercu", "facturation", "FACTURATION");
        }
        ok("/admin/comptes", "admin", "ADMIN");
        ok("/admin/sessions", "admin", "ADMIN");
    }
}
