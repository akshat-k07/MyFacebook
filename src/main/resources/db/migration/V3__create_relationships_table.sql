-- Script for PostgreSQL

CREATE TABLE relationships (
    -- id: Primary key
    id bigserial PRIMARY KEY,

    -- sender_id and receiver_id: Foreign keys linking back to the USERS table.
    -- These identify the two users involved in the relationship.
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,

    -- status: Maps to the Status enum with @Enumerated(EnumType.STRING).
    status VARCHAR(10) NOT NULL CHECK (status IN ('ACCEPTED', 'PENDING', 'BLOCKED')),

    -- timestamp: Records when the relationship/request was created or last updated.
    timestamp TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    -- Define the Foreign Key constraints for the sender
    CONSTRAINT fk_sender
        FOREIGN KEY (sender_id)
        REFERENCES users (id)
        ON DELETE CASCADE,

    -- Define the Foreign Key constraints for the receiver
    CONSTRAINT fk_receiver
        FOREIGN KEY (receiver_id)
        REFERENCES users (id)
        ON DELETE CASCADE,

    -- Ensure a user can only have one relationship entry (e.g., friend request) with another user
    CONSTRAINT unique_relationship_pair
        UNIQUE (sender_id, receiver_id)
);