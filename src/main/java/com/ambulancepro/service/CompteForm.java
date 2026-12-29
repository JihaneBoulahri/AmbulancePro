package com.ambulancepro.service;

import com.ambulancepro.domain.CodeRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/** New employee and its account, created by the administrator. */
public class CompteForm {

    @NotBlank(message = "Matricule obligatoire")
    private String matricule;
    @NotBlank(message = "Nom obligatoire")
    private String nom;
    @NotBlank(message = "Prénom obligatoire")
    private String prenom;
    @Email(message = "Email invalide")
    private String email;
    private String telephone;
    @NotNull(message = "Choisissez le type d'employé")
    private CodeRole typeEmploye;
    private List<Long> permisIds = new ArrayList<>();
    @NotBlank(message = "Login obligatoire")
    private String login;
    @Size(min = 8, message = "Au moins 8 caractères")
    private String motDePasse;
    private boolean admin;

    public String getMatricule() { return matricule; }
    public void setMatricule(String v) { matricule = v; }
    public String getNom() { return nom; }
    public void setNom(String v) { nom = v; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String v) { prenom = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String v) { telephone = v; }
    public CodeRole getTypeEmploye() { return typeEmploye; }
    public void setTypeEmploye(CodeRole v) { typeEmploye = v; }
    public List<Long> getPermisIds() { return permisIds; }
    public void setPermisIds(List<Long> v) { permisIds = v; }
    public String getLogin() { return login; }
    public void setLogin(String v) { login = v; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String v) { motDePasse = v; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean v) { admin = v; }
}
