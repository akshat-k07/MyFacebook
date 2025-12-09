package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.Instant;

@Data
@Entity
@NoArgsConstructor
@Table(name = "REACTIONS")
public class Reaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public enum ReactionType {
        LIKE,
        LOVE,
        CARE,
        HAHA,
        WOW,
        SAD,
        ANGRY
    }

    @ManyToOne
    @JoinColumn(name = "post_id", nullable=false)
    private Post post;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable=false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "reaction_type")
    private ReactionType reactionType;

    private Timestamp timestamp;

    public Reaction(Post post, User user, ReactionType reactionType) {
        this.post = post;
        this.user = user;
        this.reactionType = reactionType;
        this.timestamp = Timestamp.from(Instant.now());
    }

}
