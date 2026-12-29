package com.ambulancepro.service;

import com.ambulancepro.domain.PositionTransport;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Everything the operator enters for a transport request (cahier des charges, §1). */
public class DemandeForm {

    /** Existing establishment, or null to create a new one with the fields below. */
    private Long etablissementId;
    private String nouvelEtabReference;
    private String nouvelEtabNom;
    private String nouvelEtabEmail;
    private String nouvelEtabTelephone;
    private String nouvelEtabRue;
    private String nouvelEtabVille;
    private String nouvelEtabCodePostal;

    @NotNull(message = "La date et l'heure sont obligatoires")
    @Future(message = "La date doit être dans le futur")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateHeurePrevue;

    @NotBlank(message = "Nom obligatoire")
    private String patientNom;
    @NotBlank(message = "Prénom obligatoire")
    private String patientPrenom;
    private String patientTelephone;
    @NotBlank(message = "Adresse du patient obligatoire")
    private String patientRue;
    @NotBlank(message = "Ville obligatoire")
    private String patientVille;
    @NotBlank(message = "Code postal obligatoire")
    private String patientCodePostal;

    @NotBlank(message = "Adresse de départ obligatoire")
    private String departRue;
    @NotBlank(message = "Ville obligatoire")
    private String departVille;
    @NotBlank(message = "Code postal obligatoire")
    private String departCodePostal;
    @NotBlank(message = "Adresse d'arrivée obligatoire")
    private String arriveeRue;
    @NotBlank(message = "Ville obligatoire")
    private String arriveeVille;
    @NotBlank(message = "Code postal obligatoire")
    private String arriveeCodePostal;

    @NotNull(message = "Choisissez assis ou allongé")
    private PositionTransport position = PositionTransport.ASSIS;
    private List<Long> appareillageIds = new ArrayList<>();

    public boolean isNouvelEtablissement() {
        return etablissementId == null;
    }

    public Long getEtablissementId() { return etablissementId; }
    public void setEtablissementId(Long v) { etablissementId = v; }
    public String getNouvelEtabReference() { return nouvelEtabReference; }
    public void setNouvelEtabReference(String v) { nouvelEtabReference = v; }
    public String getNouvelEtabNom() { return nouvelEtabNom; }
    public void setNouvelEtabNom(String v) { nouvelEtabNom = v; }
    public String getNouvelEtabEmail() { return nouvelEtabEmail; }
    public void setNouvelEtabEmail(String v) { nouvelEtabEmail = v; }
    public String getNouvelEtabTelephone() { return nouvelEtabTelephone; }
    public void setNouvelEtabTelephone(String v) { nouvelEtabTelephone = v; }
    public String getNouvelEtabRue() { return nouvelEtabRue; }
    public void setNouvelEtabRue(String v) { nouvelEtabRue = v; }
    public String getNouvelEtabVille() { return nouvelEtabVille; }
    public void setNouvelEtabVille(String v) { nouvelEtabVille = v; }
    public String getNouvelEtabCodePostal() { return nouvelEtabCodePostal; }
    public void setNouvelEtabCodePostal(String v) { nouvelEtabCodePostal = v; }
    public LocalDateTime getDateHeurePrevue() { return dateHeurePrevue; }
    public void setDateHeurePrevue(LocalDateTime v) { dateHeurePrevue = v; }
    public String getPatientNom() { return patientNom; }
    public void setPatientNom(String v) { patientNom = v; }
    public String getPatientPrenom() { return patientPrenom; }
    public void setPatientPrenom(String v) { patientPrenom = v; }
    public String getPatientTelephone() { return patientTelephone; }
    public void setPatientTelephone(String v) { patientTelephone = v; }
    public String getPatientRue() { return patientRue; }
    public void setPatientRue(String v) { patientRue = v; }
    public String getPatientVille() { return patientVille; }
    public void setPatientVille(String v) { patientVille = v; }
    public String getPatientCodePostal() { return patientCodePostal; }
    public void setPatientCodePostal(String v) { patientCodePostal = v; }
    public String getDepartRue() { return departRue; }
    public void setDepartRue(String v) { departRue = v; }
    public String getDepartVille() { return departVille; }
    public void setDepartVille(String v) { departVille = v; }
    public String getDepartCodePostal() { return departCodePostal; }
    public void setDepartCodePostal(String v) { departCodePostal = v; }
    public String getArriveeRue() { return arriveeRue; }
    public void setArriveeRue(String v) { arriveeRue = v; }
    public String getArriveeVille() { return arriveeVille; }
    public void setArriveeVille(String v) { arriveeVille = v; }
    public String getArriveeCodePostal() { return arriveeCodePostal; }
    public void setArriveeCodePostal(String v) { arriveeCodePostal = v; }
    public PositionTransport getPosition() { return position; }
    public void setPosition(PositionTransport v) { position = v; }
    public List<Long> getAppareillageIds() { return appareillageIds; }
    public void setAppareillageIds(List<Long> v) { appareillageIds = v; }
}
