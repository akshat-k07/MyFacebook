--DROP TABLE IF EXISTS posts;
--
--CREATE TABLE posts (
--  id bigserial PRIMARY KEY,
--  content varchar(250) NOT NULL
--);

CREATE TABLE posts (
    id bigserial PRIMARY KEY,
    content TEXT NOT NULL,
    timestamp TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    private_post BOOLEAN DEFAULT FALSE,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);