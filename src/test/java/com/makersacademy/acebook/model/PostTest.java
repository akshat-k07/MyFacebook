package com.makersacademy.acebook.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

public class PostTest {

    @Test
    public void constructor_sets_expected_defaults_and_fields() {
        User user = new User("john@example.com");
        String content = "My first post";

        Post post = new Post(content, user);

        assertNull(post.getId(), "id should be null before persistence");
        assertEquals(content, post.getContent());
        assertNotNull(post.getTimestamp(), "timestamp should be set on creation");
        assertTrue(post.getTimestamp() instanceof Timestamp);
        assertEquals(false, post.getPrivate_post(), "private_post defaults to false");
        assertSame(user, post.getUser(), "user should be set from constructor arg");
        assertNotNull(post.getComments(), "comments list should be initialized");
        assertTrue(post.getComments().isEmpty(), "new post should have no comments");
        assertNull(post.getImagePath(), "imagePath should be null by default");
    }
}
