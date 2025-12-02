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
@Getter
@Setter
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


    public Post(String content) {
        this.content = content;
        this.timestamp = Timestamp.from(Instant.now());
//        this.timestamp = new Timestamp(System.currentTimeMillis());
        this.private_post = false;


    }
}
