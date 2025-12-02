package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Entity
@Table(name = "RELATIONSHIPS")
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

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDateTime timestamp;

    public Relationship(Long sender_id, Long receiver_id, Status status, LocalDateTime timestamp) {
        this.sender_id = sender_id;
        this.receiver_id = receiver_id;
        this.status = status;
        this.timestamp = timestamp;
    }

}
