package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    /** Busca la conversación privada entre dos usuarios (ver {@link Conversation#direct(long, long)})*/
    Optional<Conversation> findByDirectKey(String directKey);
}
