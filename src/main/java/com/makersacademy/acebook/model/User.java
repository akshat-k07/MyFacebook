package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;

import static java.lang.Boolean.TRUE;

@Data
@Entity
@Table(name = "USERS")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    private String password;
    private String status;
    private String fullName;
    private String avatar;
    private String bio;
    private Timestamp timestamp;

    public User(String email, String password) {
        this.username = email.substring(0, email.indexOf("@"));
        this.email = email;
        this.password = password;
        this.status = "OFFLINE";
        this.fullName = "*Full Name*";
        this.avatar = "https://files.catbox.moe/j56tfe.png";
        this.bio = "Enter Bio Here...";
        this.timestamp = Timestamp.from(Instant.now());
    }
}