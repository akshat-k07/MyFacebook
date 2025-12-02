--DROP TABLE IF EXISTS users;
--
--CREATE TABLE users (
--  id bigserial PRIMARY KEY,
--  username varchar(50) NOT NULL UNIQUE,
--  enabled boolean NOT NULL
--);
-- Script for PostgreSQL

CREATE TABLE users (
    id bigserial PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    status VARCHAR(10) NOT NULL CHECK (status IN ('OFFLINE', 'ONLINE', 'BANNED')),
    full_name VARCHAR(255),
    avatar VARCHAR(255),
    bio TEXT,
    timestamp TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);