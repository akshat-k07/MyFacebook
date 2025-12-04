package com.makersacademy.acebook.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

public class RelationshipTest {

    @Test
    public void constructor_sets_sender_receiver_status_and_timestamp() {
        User alice = new User("alice@example.com");
        User bob = new User("bob@example.com");

        Relationship relationship = new Relationship(alice, bob, Relationship.Status.PENDING);

        assertNull(relationship.getId(), "id should be null before persistence");
        assertSame(alice, relationship.getSender());
        assertSame(bob, relationship.getReceiver());
        assertEquals(Relationship.Status.PENDING, relationship.getStatus());
        assertNotNull(relationship.getTimestamp());
        assertTrue(relationship.getTimestamp() instanceof Timestamp);
    }
}
