package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.ConversationParticipant;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, Long> {

    Optional<ConversationParticipant> findByConversationIdAndUserId(Long conversationId, Long userId);

    /** Control de acceso: Es este usuario miembro de la conversacion?*/
    boolean existsByConversationIdAndUserId(Long conversationId, Long userId);

    /** Miembros de una conversacion, con sus datos de usuario cargados en la misma consulta*/
    @EntityGraph(attributePaths = "user")
    List<ConversationParticipant> findAllByConversationId(Long conversationId);

    /** Conversaciones de un usuario, con los datos de la conversacion cargados en la misma consulta*/
    @EntityGraph(attributePaths = "conversation")
    List<ConversationParticipant> findAllByUserId(Long userId);
}