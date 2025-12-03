-- Ensure the tables are empty before inserting, if running multiple times
TRUNCATE TABLE comments, relationships, posts, users RESTART IDENTITY;

-- ---------------------------------
-- USERS TABLE INSERT
-- ---------------------------------
INSERT INTO users (username, email, status, full_name, avatar, bio, timestamp)
VALUES
    ('Watte', 'test@testing.com', 'OFFLINE', 'Richard Watterson', 'https://files.catbox.moe/hq3ys9.jpeg', 'Travel, Food, Photography', '2020-09-01 10:37:00'),
    ('DL123', '123@gmail.com', 'ONLINE', 'David Lowe', 'https://files.catbox.moe/xevjaf.png', 'Based in New York', '2024-01-02 09:15:00'),
    ('jimmy19', 'hello@outlook.com', 'ONLINE', 'Jimbob Bobjim', 'https://files.catbox.moe/r0fp1e.jpg', 'My dog runs this account', '2017-12-02 12:27:00'),
    ('AIR_BENDER_SWAG', 'stuff@stuff.com', 'BANNED', 'Air Bender', 'https://files.catbox.moe/itxkv7.jpeg', 'Good vibes only :)', '2025-12-04 18:42:00'),
    ('snapje', 'todo@.outlook.com', 'OFFLINE', 'John Smith', 'https://files.catbox.moe/gasaty.jpg', 'Life Coach and Best Selling Author', '2021-08-02 17:11:00')
ON CONFLICT (username) DO NOTHING;

-- ---------------------------------
-- POSTS TABLE INSERT
-- ---------------------------------
-- Assuming user_id 1-5 correspond to the users created above.
INSERT INTO posts (content, user_id, timestamp)
VALUES
    ('hello acebook', 1, '2017-12-01 15:38:00'),
    ('this site sucks', 3, '2018-12-01 15:41:00'),
    ('this site is actually quite cool', 4, '2025-12-01 15:42:00'),
    ('I bought an overpriced quesadilla', 1, '2021-12-01 15:42:00'),
    ('Improve the webite', 2, '2024-12-01 15:43:00');

-- ---------------------------------
-- RELATIONSHIPS TABLE INSERT
-- ---------------------------------
INSERT INTO relationships (sender_id, receiver_id, status, timestamp)
VALUES
    (2, 1, 'ACCEPTED', '2016-08-07 01:23:00'),
    (4, 5, 'ACCEPTED', '2019-05-05 13:04:00'),
    (5, 3, 'BLOCKED', '2022-03-24 23:45:00'),
    (3, 2, 'PENDING', '2021-06-07 13:37:00'),
    (3, 4, 'PENDING', '2025-03-01 14:11:00');

-- ---------------------------------
-- COMMENTS TABLE INSERT
-- ---------------------------------
INSERT INTO comments (text, post_id, user_id, timestamp)
VALUES
    ('This post sucks. DELETE IT NOW!!!', 2, 4, '2021-12-02 15:37:00'),
    ('Great photos!', 1, 5, '2025-12-03 18:20:00'),
    ('OOoo where is this?', 1, 1, '2023-12-01 10:10:00'),
    ('Well said.', 3, 1, '2025-12-16 11:37:00'),
    ('I HATE YOU!', 4, 4, '2020-12-30 03:41:00');