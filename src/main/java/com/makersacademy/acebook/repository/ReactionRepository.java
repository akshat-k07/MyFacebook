package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.Reaction;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ReactionRepository extends CrudRepository<Reaction, Long> {
    Optional<Reaction> findByPostAndUser(Post post, User user);
    Long countByPostAndReactionType(Post post, Reaction.ReactionType reactionType);
    boolean existsByUserAndPost(User user, Post post);
}
