package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    /** Primera pagina del historial: los mensajes mas recientes. Utiliza PageRequest.of(0, size) como objeto pageable*/
    @EntityGraph(attributePaths = "sender")
    List<Message> findByConversationIdOrderByIdDesc(Long conversationId, Pageable pageable);

    /** Paginas siguientes: mensajes anteriores al identificador del mensaje indicado*/
    @EntityGraph(attributePaths = "sender")
    List<Message> findByConversationIdAndIdLessThanOrderByIdDesc(Long conversationId, Long beforeId, Pageable pageable);

    /** Contador de mensajes no leidos. Utiliza 0 como lastReadMessageId si el participante todavia no ha leído ningun mensaje*/
    long countByConversationIdAndIdGreaterThan(Long conversationId, Long lastReadMessageId);
}
