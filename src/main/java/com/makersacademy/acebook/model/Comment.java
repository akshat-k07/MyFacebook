package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Setter;

import java.sql.Timestamp;

@Data
@Entity
@Table(name = "COMMENTS")
public class Comment {
    private String text;

    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long postId;
    private Long userId;
    private Timestamp createdAt = new Timestamp(System.currentTimeMillis());
    
    public Comment(Long user, String text) {
        this.userId = user;
        this.text = text;
    }

    public Comment(String text, Long postId, Long userId) {
        this.text = text;
        this.postId = postId;
        this.userId = userId;
    }


    public Comment() {

    }
}
