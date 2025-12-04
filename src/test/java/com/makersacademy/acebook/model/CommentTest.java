package com.makersacademy.acebook.model;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;

public class CommentTest {

    @Test
    public void constructor_sets_text_links_and_timestamp() {
        User user = new User("test@example.com");
        Post post = new Post("This is a test post!", user);

        String text = "This is a test comment!";
        Comment comment = new Comment(text, post, user);

        assertNull(comment.getId(), "id should be null before persistence");
        assertEquals(text, comment.getText());
        assertSame(user, comment.getUser());
        assertSame(post, comment.getPost());
        assertNotNull(comment.getTimestamp());
        assertTrue(comment.getTimestamp() instanceof Timestamp);
    }
}
