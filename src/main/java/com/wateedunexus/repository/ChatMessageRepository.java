package com.wateedunexus.repository;

import com.wateedunexus.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    /** Every message this user sent or received, newest first — the raw material ChatController
        groups into a conversation list (one row per distinct other-party). */
    List<ChatMessage> findBySenderIdOrRecipientIdOrderByCreatedAtDesc(Long senderId, Long recipientId);

    /** The thread with one specific other party, oldest first (how a conversation reads top-to-bottom). */
    List<ChatMessage> findBySenderIdAndRecipientIdOrRecipientIdAndSenderIdOrderByCreatedAtAsc(
            Long senderId1, Long recipientId1, Long recipientId2, Long senderId2);
}
