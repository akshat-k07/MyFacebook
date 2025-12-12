package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Message;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends CrudRepository<Message, Long> {
    @Query("SELECT m FROM Message m WHERE (m.sender.id = :u1 AND m.recipient.id = :u2) OR (m.sender.id = :u2 AND m.recipient.id = :u1) ORDER BY m.timestamp ASC")
    List<Message> findConversation(@Param("u1") Long user1Id, @Param("u2") Long user2Id);

    @Query("SELECT m FROM Message m WHERE m.sender.id = :uid OR m.recipient.id = :uid ORDER BY m.timestamp DESC")
    List<Message> findAllInvolving(@Param("uid") Long userId);
}
