CREATE TABLE reactions (
    id bigserial PRIMARY KEY,

    -- post_id and user_id: Foreign keys linking back to the POSTS and USERS table.
    -- These identify the user who is reacting and the post they are reacting to.
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    -- reaction: Maps to the Emotion enum with @Enumerated(EnumType.STRING).
    reaction_type VARCHAR(10) NOT NULL CHECK (reaction_type IN ('LIKE', 'LOVE', 'CARE', 'HAHA', 'WOW', 'SAD', 'ANGRY')),

    -- timestamp: Records when the reaction was made
    timestamp TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    -- Enforce only one reaction per post per user
    CONSTRAINT uq_reaction_post_user
        UNIQUE (post_id, user_id),

    -- Define Foreign Key Constraints
    CONSTRAINT fk_reaction_post
        FOREIGN KEY (post_id)
        REFERENCES posts (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_reaction_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);