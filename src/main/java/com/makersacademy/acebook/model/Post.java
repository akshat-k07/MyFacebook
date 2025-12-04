package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.Instant;


@Data
@Entity
@NoArgsConstructor
@Table(name = "POSTS")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content;
    private Timestamp timestamp;
    private Boolean private_post;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String imagePath;

    public Post(String content, User user) {
        this.content = content;
        this.timestamp = Timestamp.from(Instant.now());
        this.private_post = false;
        this.user = user;
    }
}
