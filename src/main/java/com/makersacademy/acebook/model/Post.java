package com.makersacademy.acebook.model;

import jakarta.persistence.*;
// Import for List and initialize it
import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Formula;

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
    @OneToMany(mappedBy = "post")
    private List<Comment> comments = new ArrayList<>();

    private String imageUrl;
    private String mediaUrl;
    private String mediaType;

    @OneToMany(mappedBy = "post")
    private List<Reaction> reactions = new ArrayList<>();

    // Calculated field, not a column in the Post table
    @Formula("(SELECT COUNT(*) FROM reactions r WHERE r.post_id = id)")
    private Long reactionCount;

    public Post(String content, User user) {
        this.content = content;
        this.timestamp = Timestamp.from(Instant.now());
        this.private_post = false;
        this.user = user;
    }
}