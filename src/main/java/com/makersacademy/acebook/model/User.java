package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor; // Not strictly needed due to @Data + custom constructor, but good practice
import lombok.Setter; // Not strictly needed due to @Data

import java.sql.Timestamp;
import java.time.Instant;

@Data
@Entity
@Table(name = "USERS")
@NoArgsConstructor // Added for clarity/JPA best practice
public class User {

    // Define the enum within the class or in its own file
    public enum Status {
        OFFLINE,
        ONLINE,
        BANNED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    private String password;

    // Use @Enumerated to ensure the enum is stored as a string name in the database
    @Enumerated(EnumType.STRING)
    private Status status;

    private String fullName;
    private String avatar;
    private String bio;
    private Timestamp timestamp;

    public User(String email, String password) {
        this.username = email.substring(0, email.indexOf("@"));
        this.email = email;
        this.password = password;
        this.status = Status.OFFLINE;
        this.fullName = "*Full Name*";
        this.avatar = "https://files.catbox.moe/j56tfe.png";
        this.bio = "Enter Bio Here...";
        this.timestamp = Timestamp.from(Instant.now());
    }
}