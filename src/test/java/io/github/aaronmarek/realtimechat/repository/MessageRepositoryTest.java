package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.Conversation;
import io.github.aaronmarek.realtimechat.entity.Message;
import io.github.aaronmarek.realtimechat.entity.User;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MessageRepositoryTest extends AbstractRepositoryTest {

    private User alice;
    private Conversation room;

    @BeforeEach
    void createUserAndRoom() {
        alice = saveUser("alice");
        room = conversations.saveAndFlush(Conversation.room("general"));
    }

    @Test
    void readsTheHistoryInPagesFromNewestToOldest() {
        sendMessages(room, 5);

        List<Message> firstPage = messages.findByConversationIdOrderByIdDesc(room.getId(), PageRequest.of(0, 2));
        assertThat(firstPage).extracting(Message::getContent).containsExactly("message 5", "message 4");

        Long oldestIdOfFirstPage = firstPage.get(1).getId();
        List<Message> secondPage = messages.findByConversationIdAndIdLessThanOrderByIdDesc(
                room.getId(), oldestIdOfFirstPage, PageRequest.of(0, 2));
        assertThat(secondPage).extracting(Message::getContent).containsExactly("message 3", "message 2");
    }

    @Test
    void historyDoesNotIncludeMessagesOfOtherConversations() {
        sendMessages(room, 2);
        Conversation other = conversations.saveAndFlush(Conversation.room("random"));
        sendMessages(other, 3);

        List<Message> history = messages.findByConversationIdOrderByIdDesc(room.getId(), PageRequest.of(0, 10));

        assertThat(history).hasSize(2);
    }

    @Test
    void countsTheMessagesAfterTheReadPosition() {
        List<Message> sent = sendMessages(room, 5);
        Long thirdMessageId = sent.get(2).getId();

        assertThat(messages.countByConversationIdAndIdGreaterThan(room.getId(), thirdMessageId)).isEqualTo(2);
        assertThat(messages.countByConversationIdAndIdGreaterThan(room.getId(), 0L)).isEqualTo(5);
    }

    @Test
    void loadsTheSenderTogetherWithEachMessage() {
        sendMessages(room, 3);
        em.flush();
        em.clear();

        List<Message> history = messages.findByConversationIdOrderByIdDesc(room.getId(), PageRequest.of(0, 10));

        assertThat(history).hasSize(3);
        assertThat(history).allSatisfy(message ->
                assertThat(Hibernate.isInitialized(message.getSender())).isTrue());
    }

    private List<Message> sendMessages(Conversation conversation, int count) {
        List<Message> sent = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            sent.add(messages.saveAndFlush(new Message(conversation, alice, "message " + i)));
        }
        return sent;
    }
}