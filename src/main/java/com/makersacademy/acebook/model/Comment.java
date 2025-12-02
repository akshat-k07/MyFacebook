package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.Instant;

@Data
@NoArgsConstructor
@Entity
@Table(name = "COMMENTS")
public class Comment {
    private String text;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long postId;
    private Long userId;
    private Timestamp createdAt = Timestamp.from(Instant.now());


    public Comment(Long user, String text) {
        this.userId = user;
        this.text = text;

    }

    public Comment(String text, Long postId, Long userId) {
        this.text = text;
        this.postId = postId;
        this.userId = userId;
    }

}
