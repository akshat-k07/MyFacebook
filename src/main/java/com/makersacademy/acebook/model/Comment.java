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
    private Timestamp timestamp;

    @ManyToOne
    @JoinColumn(name="user_id", nullable=false)
    private User userId;

    @ManyToOne
    @JoinColumn(name="post_id", nullable=false)
    private Post postId;


    public Comment(String text, Post postId, User userId) {
        this.text = text;
        this.postId = postId;
        this.userId = userId;
        this.timestamp = Timestamp.from(Instant.now());
    }


}
