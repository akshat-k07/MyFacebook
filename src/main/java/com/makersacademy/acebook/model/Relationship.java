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

    private Long sender_id;
    private Long receiver_id;

    public enum Status {
        ACCEPTED,
        PENDING,
        BLOCKED
    }

    @ManyToOne
    @JoinColumn(name="sender_id", nullable=false)
    private User sender;

    @ManyToOne
    @JoinColumn(name="receiver_id", nullable=false)
    private User receiver;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Timestamp timestamp;

    public Relationship(User sender, User receiver, Status status) {
        this.sender = sender;
        this.receiver = receiver;
        this.status = status;
        this.timestamp = Timestamp.from(Instant.now());
    }

}
