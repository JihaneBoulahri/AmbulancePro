package com.ambulancepro.web;

import com.ambulancepro.repository.MessageEnvoyeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Outbox of the Messagerie: what was sent to establishments and partners. */
@Controller
public class MessagesController {

    private final MessageEnvoyeRepository messages;

    public MessagesController(MessageEnvoyeRepository messages) {
        this.messages = messages;
    }

    @GetMapping("/messages")
    public String liste(Model model) {
        model.addAttribute("menu", "messages");
        model.addAttribute("messages", messages.findTop50ByOrderByDateEnvoiDesc());
        return "messages";
    }
}
