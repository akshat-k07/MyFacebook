package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface RelationshipRepository extends CrudRepository<Relationship, Long> {
    List<Relationship> findBySenderIdOrReceiverId(Long senderId, Long receiverId);
    Optional<Relationship> findBySenderIdAndReceiverId(Long senderId, Long receiverId);
}
