CREATE TABLE comments (
    id bigserial PRIMARY KEY,

    -- Content of the comment, TEXT for potential length
    text TEXT NOT NULL,

    -- Foreign Key to the POSTS table
    post_id BIGINT NOT NULL,

    -- Foreign Key to the USERS table
    user_id BIGINT NOT NULL,

    -- Timestamp for creation time
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    -- Define Foreign Key Constraints
    CONSTRAINT fk_comment_post
        FOREIGN KEY (post_id)
        REFERENCES posts (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_comment_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);