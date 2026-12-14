package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.Conversation;
import io.github.aaronmarek.realtimechat.entity.ConversationParticipant;
import io.github.aaronmarek.realtimechat.entity.ParticipantRole;
import io.github.aaronmarek.realtimechat.entity.User;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversationParticipantRepositoryTest extends AbstractRepositoryTest {

    @Test
    void tellsWhetherAUserBelongsToAConversation() {
        User alice = saveUser("alice");
        User bob = saveUser("bob");
        Conversation room = conversations.saveAndFlush(Conversation.room("general"));
        participants.saveAndFlush(new ConversationParticipant(room, alice, ParticipantRole.OWNER));

        assertThat(participants.existsByConversationIdAndUserId(room.getId(), alice.getId())).isTrue();
        assertThat(participants.existsByConversationIdAndUserId(room.getId(), bob.getId())).isFalse();
    }

    @Test
    void findsTheParticipationOfAUserInAConversation() {
        User alice = saveUser("alice");
        Conversation room = conversations.saveAndFlush(Conversation.room("general"));
        participants.saveAndFlush(new ConversationParticipant(room, alice, ParticipantRole.OWNER));

        ConversationParticipant found = participants
                .findByConversationIdAndUserId(room.getId(), alice.getId())
                .orElseThrow();

        assertThat(found.getRole()).isEqualTo(ParticipantRole.OWNER);
    }

    @Test
    void rejectsTheSameUserTwiceInTheSameConversation() {
        User alice = saveUser("alice");
        Conversation room = conversations.saveAndFlush(Conversation.room("general"));
        participants.saveAndFlush(new ConversationParticipant(room, alice, ParticipantRole.OWNER));
        ConversationParticipant duplicated = new ConversationParticipant(room, alice, ParticipantRole.MEMBER);

        assertThatThrownBy(() -> participants.saveAndFlush(duplicated))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void loadsTheUserTogetherWithEachParticipant() {
        User alice = saveUser("alice");
        User bob = saveUser("bob");
        Conversation room = conversations.saveAndFlush(Conversation.room("general"));
        participants.saveAndFlush(new ConversationParticipant(room, alice, ParticipantRole.OWNER));
        participants.saveAndFlush(new ConversationParticipant(room, bob, ParticipantRole.MEMBER));
        em.flush();
        em.clear(); // forget everything in memory: the next query must read from the database

        List<ConversationParticipant> members = participants.findAllByConversationId(room.getId());

        assertThat(members).hasSize(2);
        assertThat(members).allSatisfy(member ->
                assertThat(Hibernate.isInitialized(member.getUser())).isTrue());
    }

    @Test
    void listsTheConversationsOfAUserWithTheirData() {
        User alice = saveUser("alice");
        Conversation general = conversations.saveAndFlush(Conversation.room("general"));
        Conversation random = conversations.saveAndFlush(Conversation.room("random"));
        participants.saveAndFlush(new ConversationParticipant(general, alice, ParticipantRole.OWNER));
        participants.saveAndFlush(new ConversationParticipant(random, alice, ParticipantRole.MEMBER));
        em.flush();
        em.clear();

        List<ConversationParticipant> memberships = participants.findAllByUserId(alice.getId());

        // Check "initialized" first: reading a name would load a lazy proxy and hide the result.
        assertThat(memberships).allSatisfy(membership ->
                assertThat(Hibernate.isInitialized(membership.getConversation())).isTrue());
        assertThat(memberships)
                .extracting(membership -> membership.getConversation().getName())
                .containsExactlyInAnyOrder("general", "random");
    }
}