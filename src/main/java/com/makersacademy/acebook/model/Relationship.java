package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.Instant;


@Data
@Entity
@Table(name = "RELATIONSHIPS")
@NoArgsConstructor
public class Relationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public enum Status {
        ACCEPTED,
        PENDING,
        BLOCKED
    }

    @ManyToOne
    @JoinColumn(name="sender_id", nullable=false)
    private User sender_id;

    @ManyToOne
    @JoinColumn(name="receiver_id", nullable=false)
    private User receiver_id;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Timestamp timestamp;

    public Relationship(User sender_id, User receiver_id, Status status) {
        this.sender_id = sender_id;
        this.receiver_id = receiver_id;
        this.status = status;
        this.timestamp = Timestamp.from(Instant.now());
    }

}
