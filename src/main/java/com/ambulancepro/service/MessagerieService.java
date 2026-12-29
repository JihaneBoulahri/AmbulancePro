package com.ambulancepro.service;

import com.ambulancepro.domain.MessageEnvoye;
import com.ambulancepro.repository.MessageEnvoyeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * The « Messagerie » boundary of the sequence diagrams. Messages are kept in an outbox
 * (visible in the app) and logged; plugging a real mail server only changes this class.
 */
@Service
public class MessagerieService {

    private static final Logger log = LoggerFactory.getLogger(MessagerieService.class);
    private final MessageEnvoyeRepository messages;

    public MessagerieService(MessageEnvoyeRepository messages) {
        this.messages = messages;
    }

    public void envoyer(String destinataire, String sujet, String contenu) {
        messages.save(new MessageEnvoye(destinataire, sujet, contenu));
        log.info("Message envoyé à {} : {}", destinataire, sujet);
    }
}
