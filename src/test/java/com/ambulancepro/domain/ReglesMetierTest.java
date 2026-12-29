package com.ambulancepro.domain;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Constraints and state machines of the conception, without a database. */
class ReglesMetierTest {

    private long ids = 1;

    private <T> T avecId(T o) {
        ReflectionTestUtils.setField(o, "id", ids++);
        return o;
    }

    private final Permis b = avecId(new Permis("B", "VL"));
    private final Permis c1 = avecId(new Permis("C1", "PL"));
    private final AppareillageMedical o2 = avecId(new AppareillageMedical("O2", "Oxygène"));
    private final ServicePlanning sp = avecId(new ServicePlanning("PL", "P", "S", null, null));
    private final ServiceFacturation sf = avecId(new ServiceFacturation("FA", "F", "S", null, null));
    private final EtablissementSante chu = avecId(EtablissementSante.creerParFacturation("CHU", "CHU", "a@b.c", null,
            new Adresse("r", "v", "1"), sf));

    private Chauffeur chauffeur(Permis... ps) {
        Chauffeur c = avecId(new Chauffeur("C" + ids, "N", "P", null, null));
        for (Permis p : ps) {
            c.ajouterPermis(p);
        }
        return c;
    }

    private Vehicule ambulance(TypeVehicule type) {
        Vehicule v = avecId(new Vehicule("AMB-" + ids, type, EnumSet.allOf(PositionTransport.class)));
        v.equiper(o2);
        return v;
    }

    private DemandeTransport demandeEnCours(PositionTransport position, AppareillageMedical... besoins) {
        ConditionTransport c = new ConditionTransport(position);
        for (AppareillageMedical a : besoins) {
            c.ajouterAppareillage(a);
        }
        DemandeTransport d = avecId(DemandeTransport.urgente(sp, chu, new Patient("N", "P", null, new Adresse("r", "v", "1")),
                LocalDateTime.now().plusHours(1), new Adresse("a", "v", "1"), new Adresse("b", "v", "1"), c));
        d.demarrerTraitement(sp);
        return d;
    }

    @Test
    void principalEtRemplacantDoiventEtreDifferents() {
        Chauffeur c = chauffeur(b);
        TypeVehicule amb = avecId(new TypeVehicule("AMB", "Ambulance", b));
        assertThatThrownBy(() -> new Transport(demandeEnCours(PositionTransport.ALLONGE), ambulance(amb), c, c, BigDecimal.TEN))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("différents");
    }

    @Test
    void lesDeuxChauffeursDoiventAvoirLePermisDuVehicule() {
        TypeVehicule lourd = avecId(new TypeVehicule("ASSU", "Lourde", c1));
        assertThatThrownBy(() -> new Transport(demandeEnCours(PositionTransport.ASSIS), ambulance(lourd),
                chauffeur(b, c1), chauffeur(b), BigDecimal.TEN))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("C1");
    }

    @Test
    void leVehiculeDoitAvoirLesAppareillagesDemandes() {
        TypeVehicule vsl = avecId(new TypeVehicule("VSL", "VSL", b));
        Vehicule sansO2 = avecId(new Vehicule("VSL-1", vsl, EnumSet.of(PositionTransport.ASSIS)));
        assertThat(sansO2.convientPour(demandeEnCours(PositionTransport.ASSIS, o2))).isFalse();
        assertThat(sansO2.convientPour(demandeEnCours(PositionTransport.ALLONGE))).isFalse();
        assertThat(ambulance(vsl).convientPour(demandeEnCours(PositionTransport.ALLONGE, o2))).isTrue();
    }

    @Test
    void cycleDeVieDeLaDemandeEtDuTransport() {
        TypeVehicule amb = avecId(new TypeVehicule("AMB", "Ambulance", b));
        DemandeTransport d = demandeEnCours(PositionTransport.ALLONGE, o2);
        Transport t = new Transport(d, ambulance(amb), chauffeur(b), chauffeur(b), new BigDecimal("75.00"));
        d.marquerTraitee();
        d.marquerConfirmee();
        assertThat(d.getStatut()).isEqualTo(StatutDemande.CONFIRMEE);

        assertThatThrownBy(t::terminer).isInstanceOf(RegleMetierException.class);
        t.demarrer();
        t.terminer();
        t.enregistrerInfos(10, "bouchons");
        assertThat(t.getStatut()).isEqualTo(StatutTransport.TERMINE);
        assertThat(t.getRetardMinutes()).isEqualTo(10);
    }

    @Test
    void transmissionAuPartenaireSeulementPendantLeTraitement() {
        DemandeTransport d = demandeEnCours(PositionTransport.ASSIS);
        Transmission tr = d.transmettreAuPartenaire(new EntreprisePartenaire("Atlas", "Z", "z@a.ma", null), "rien de libre");
        assertThat(d.getStatut()).isEqualTo(StatutDemande.TRANSMISE_PARTENAIRE);
        assertThat(tr.getMotif()).isEqualTo("rien de libre");
        assertThatThrownBy(d::marquerTraitee).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void factureRejeteeLibereSesTransports_factureTransmiseLesFacture() {
        TypeVehicule amb = avecId(new TypeVehicule("AMB", "Ambulance", b));
        Transport t1 = termine(amb, "45.00");
        Transport t2 = termine(amb, "75.00");

        Facture f = Facture.generer(chu, List.of(t1, t2), sf);
        assertThat(f.getMontantTotal()).isEqualByComparingTo("120.00");
        assertThatThrownBy(f::valider).isInstanceOf(RegleMetierException.class); // must be checked first
        f.controler();
        f.rejeter("erreur de tarif");
        assertThat(t1.getFacture()).isNull();

        Facture f2 = Facture.generer(chu, List.of(t1, t2), sf);
        f2.controler();
        f2.valider();
        f2.transmettre();
        assertThat(f2.getStatut()).isEqualTo(StatutFacture.ENVOYEE);
        assertThat(t1.getStatut()).isEqualTo(StatutTransport.FACTURE);
        assertThatThrownBy(() -> Facture.generer(chu, List.of(t1), sf)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void compteBloqueAuTroisiemeEchec() {
        Utilisateur u = new Utilisateur("x", "hash", chauffeur(b));
        assertThat(u.enregistrerEchec()).isFalse();
        assertThat(u.enregistrerEchec()).isFalse();
        assertThat(u.enregistrerEchec()).isTrue();
        assertThat(u.isActif()).isFalse();
        u.debloquer();
        assertThat(u.isActif()).isTrue();
        assertThat(u.getNbEchecsConnexion()).isZero();
    }

    @Test
    void etablissementCreeParOperateurEstAValider() {
        Operateur op = avecId(new Operateur("OP", "O", "P", null, null));
        EtablissementSante e = avecId(EtablissementSante.creerParOperateur("NEW", "Nouveau", null, null,
                new Adresse("r", "v", "1"), op));
        DemandeCreation dc = new DemandeCreation(e, op);
        assertThat(e.getStatut()).isEqualTo(StatutEtablissement.A_VALIDER);
        assertThatThrownBy(() -> dc.refuser(sf, " ")).isInstanceOf(RegleMetierException.class);
        dc.valider(sf);
        assertThat(e.getStatut()).isEqualTo(StatutEtablissement.VALIDE);
        assertThatThrownBy(() -> dc.valider(sf)).isInstanceOf(RegleMetierException.class);
    }

    private Transport termine(TypeVehicule type, String montant) {
        DemandeTransport d = demandeEnCours(PositionTransport.ALLONGE, o2);
        Transport t = avecId(new Transport(d, ambulance(type), chauffeur(b), chauffeur(b), new BigDecimal(montant)));
        t.demarrer();
        t.terminer();
        return t;
    }
}
