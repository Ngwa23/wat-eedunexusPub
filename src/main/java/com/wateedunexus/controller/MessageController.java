package com.wateedunexus.controller;

import com.wateedunexus.model.Message;
import com.wateedunexus.repository.MessageRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public: POST /api/messages (contact form + live chat).
 * Protected: GET/PUT/DELETE (staff customer-service inbox) — enforced by SecurityConfig.
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController extends AbstractCrudController<Message> {

    private final MessageRepository messageRepository;

    public MessageController(MessageRepository repository) {
        super(repository);
        this.messageRepository = repository;
    }

    @Override
    @GetMapping
    public List<Message> list() {
        return messageRepository.findAllByOrderByCreatedAtDesc();
    }
}
