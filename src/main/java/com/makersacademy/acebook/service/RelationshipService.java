package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.RelationshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RelationshipService {
    @Autowired
    RelationshipRepository relationshipRepository;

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
            if (relationship.getStatus() == Relationship.Status.ACCEPTED) {
                if (relationship.getSender().getId().equals(currentUserId)) {
                    friends.add(relationship.getReceiver()); // current user is sender → take receiver
                } else {
                    friends.add(relationship.getSender());  // current user is receiver → take sender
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
}
