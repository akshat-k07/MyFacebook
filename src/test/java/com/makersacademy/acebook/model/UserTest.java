package com.makersacademy.acebook.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void constructor_sets_defaults_and_derives_username() {
        String email = "alice@example.com";
        User user = new User(email);

        assertNull(user.getId(), "id should be null before persistence");
        assertEquals(email, user.getEmail());
        assertEquals("alice", user.getUsername(), "username should be derived from email prefix");
        assertEquals(User.Status.OFFLINE, user.getStatus(), "default status should be OFFLINE");
        assertEquals("*Full Name*", user.getFull_name());
        assertEquals("https://files.catbox.moe/j56tfe.png", user.getAvatar());
        assertEquals("Enter Bio Here...", user.getBio());
        assertNotNull(user.getTimestamp(), "timestamp should be set on creation");
        assertTrue(user.getTimestamp() instanceof Timestamp);
    }
}
