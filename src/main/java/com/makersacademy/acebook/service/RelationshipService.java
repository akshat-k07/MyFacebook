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
            List<User> requests,
            List<User> blocked
    ) {}

    public FriendsData getFriendsData(User currentUser) {

        List<User> friends = new ArrayList<>();
        List<User> pending = new ArrayList<>();
        List<User> requests = new ArrayList<>();
        List<User> blocked = new ArrayList<>();

        // Grab all relationship records for current user
        Long currentUserId = currentUser.getId();
        List<Relationship> currentUserRelationships = relationshipRepository.findBySenderIdOrReceiverId(currentUserId, currentUserId);

        // Loop through currentUserRelationships. Add friends, pending friends and requests to respective lists.
        for (Relationship relationship : currentUserRelationships) {
            if (relationship.getStatus() == Relationship.Status.ACCEPTED) {
                if (relationship.getSender().getId().equals(currentUserId)) {
   
                    friends.add(relationship.getReceiver()); // current user is sender → take receiver
                } else {
                    friends.add(relationship.getSender());
                }
            } else if (relationship.getStatus() == Relationship.Status.PENDING) {
                if (relationship.getSender().getId().equals(currentUserId)) {
                    pending.add(relationship.getReceiver()); // current user is sender → take receiver
                } else {
                    requests.add(relationship.getSender());  // current user is receiver → take sender
                }
            } else if (relationship.getStatus() == Relationship.Status.BLOCKED) {
                if (relationship.getSender().getId().equals(currentUserId)) {
                    blocked.add(relationship.getReceiver());
                } else {
                    blocked.add(relationship.getSender());
                }
            }

        }
        return new FriendsData(friends, pending, requests, blocked);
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

    public void blockRelationship(User currentUser, Long friendUserId) {
        Optional<Relationship> pendingRelationship =
                relationshipRepository.findBetweenUsers(currentUser.getId(), friendUserId)
                        .filter(r -> r.getStatus() == Relationship.Status.PENDING);
        Optional<Relationship> activeRelationship =
                relationshipRepository.findBetweenUsers(currentUser.getId(), friendUserId)
                        .filter(r -> r.getStatus() == Relationship.Status.ACCEPTED);
        User blockUser = userRepository.findById(friendUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User to block is not found."
                ));
        pendingRelationship.ifPresent(relationshipRepository::delete);
        activeRelationship.ifPresent(relationshipRepository::delete);
        Relationship newRelationship = new Relationship(currentUser, blockUser, Relationship.Status.BLOCKED);
        relationshipRepository.save(newRelationship);
    }

    public void unblockRelationship(User currentUser, Long blockedUserId) {
        Long currentUserId = currentUser.getId();

        // Find the BLOCKED relationship between currentUser and blockedUser
        Optional<Relationship> blockedRelationship =
                relationshipRepository.findBetweenUsers(currentUserId, blockedUserId)
                        .filter(r -> r.getStatus() == Relationship.Status.BLOCKED);

        if (blockedRelationship.isPresent()) {
            relationshipRepository.delete(blockedRelationship.get());
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Blocked relationship not found.");
        }
    }

    public void cancelFriendRequest(Long senderId, Long receiverId) {
        Optional<Relationship> pending = relationshipRepository
                .findBySenderIdAndReceiverIdAndStatus(
                        senderId,
                        receiverId,
                        Relationship.Status.PENDING
                );

        pending.ifPresent(relationshipRepository::delete);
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

    public void removeFriend(Long userId, Long friendId) {
        Optional<Relationship> friendship =
                relationshipRepository.findAcceptedBetweenUsers(userId, friendId);
        friendship.ifPresent(relationshipRepository::delete);
    }
}