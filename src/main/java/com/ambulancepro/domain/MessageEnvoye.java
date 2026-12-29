package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

/** Outbox of the « Messagerie » boundary: confirmations, transmissions to partners, invoices. */
@Entity
public class MessageEnvoye {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String destinataire;
    private String sujet;
    @Column(length = 4000)
    private String contenu;
    private LocalDateTime dateEnvoi;

    protected MessageEnvoye() {
    }

    public MessageEnvoye(String destinataire, String sujet, String contenu) {
        this.destinataire = destinataire;
        this.sujet = sujet;
        this.contenu = contenu;
        this.dateEnvoi = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getDestinataire() { return destinataire; }
    public String getSujet() { return sujet; }
    public String getContenu() { return contenu; }
    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
}
