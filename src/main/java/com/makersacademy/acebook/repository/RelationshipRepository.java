package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RelationshipRepository extends CrudRepository<Relationship, Long> {
    List<Relationship> findBySenderIdOrReceiverId(Long senderId, Long receiverId);

    Optional<Relationship> findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    @Query("SELECT r FROM Relationship r WHERE " +
            "(r.sender.id = :userId1 AND r.receiver.id = :userId2) OR " +
            "(r.sender.id = :userId2 AND r.receiver.id = :userId1)")
    Optional<Relationship> findBetweenUsers(@Param("userId1") Long userId1,
                                            @Param("userId2") Long userId2);

    @Query("""
    SELECT r FROM Relationship r
    WHERE 
        ((r.sender.id = :userId AND r.receiver.id = :friendId)
        OR (r.sender.id = :friendId AND r.receiver.id = :userId))
        AND r.status = 'ACCEPTED'
    """)
    Optional<Relationship> findAcceptedBetweenUsers(Long userId, Long friendId);
    Optional<Relationship> findBySenderIdAndReceiverIdAndStatus(
            Long senderId,
            Long receiverId,
            Relationship.Status status
    );

}
