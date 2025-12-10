package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.RelationshipRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class RelationshipService {
    @Autowired
    RelationshipRepository relationshipRepository;
    @Autowired
    UserRepository userRepository;

    // Java record = shorthand for a data transfer object class
    public record FriendsData(
            List<User> friends,
            List<User> pending,
            List<User> requests
    ) {}

    public FriendsData getFriendsData(User currentUser) {

        List<User> friends = new ArrayList<>();
        List<User> pending = new ArrayList<>();
        List<User> requests = new ArrayList<>();

        // Grab all relationship records for current user
        Long currentUserId = currentUser.getId();
        List<Relationship> currentUserRelationships = relationshipRepository.findBySenderIdOrReceiverId(currentUserId, currentUserId);

        // Loop through currentUserRelationships. Add friends, pending friends and requests to respective lists.
        for (Relationship relationship: currentUserRelationships) {
            System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            System.out.println(relationship);
            if (relationship.getStatus() == Relationship.Status.ACCEPTED) {
                if (relationship.getSender().getId().equals(currentUserId)) {
                    System.out.println("ADDING FRIEND");
                    friends.add(relationship.getReceiver()); // current user is sender → take receiver
                } else {
                    friends.add(relationship.getSender());
                    System.out.println("ADDING FRIEND");// current user is receiver → take sender
                }
            } else if (relationship.getStatus() == Relationship.Status.PENDING) {
                if (relationship.getSender().getId().equals(currentUserId)) {
                    pending.add(relationship.getReceiver()); // current user is sender → take receiver
                } else {
                    requests.add(relationship.getSender());  // current user is receiver → take sender
                }
            }
        }
        return new FriendsData(friends, pending, requests);
    }

    public void acceptRelationship(Long currentUserId, Long friendUserId) {
        Relationship relationship = relationshipRepository.findBySenderIdAndReceiverId(friendUserId, currentUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Incoming friend request not found."
                ));
        relationship.setStatus(Relationship.Status.ACCEPTED);
        relationshipRepository.save(relationship);
    }

    public void requestRelationship(User currentUser, Long friendUserId) {
        User requestedFriend = userRepository.findById(friendUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User receiving friend request not found."
                ));
        Relationship newRelationship = new Relationship(currentUser, requestedFriend, Relationship.Status.PENDING);
        relationshipRepository.save(newRelationship);
    }

    public String getRelationshipToCurrentUser(Long currentUserId, Long profileUserId) {
        String relationshipStatus;
        if (Objects.equals(currentUserId, profileUserId)) {
            return "OWN PROFILE";
        }
        Optional<Relationship> relationship = relationshipRepository.findBetweenUsers(currentUserId, profileUserId);
        if (relationship.isPresent()) {
            return String.valueOf(relationship.get().getStatus());
        } else {
            return "NONE";
        }
    }
}
