-- ---------------------------------
-- 20 MORE USERS
-- ---------------------------------
INSERT INTO users (username, email, status, full_name, avatar, bio, timestamp)
VALUES
    ('skyWatcher', 'skywatcher@mail.com', 'ONLINE', 'Noah Briggs',
     'https://files.catbox.moe/hq3ys9.jpeg', 'Watching clouds so you don’t have to.',
     '2022-09-14 14:20:00'),

    ('lunaMist', 'luna@moonmail.com', 'OFFLINE', 'Luna Avery',
     'https://files.catbox.moe/xevjaf.png', 'Moon child & night dreamer.',
     '2021-03-28 09:50:00'),

    ('techGuru88', 'tech88@gmail.com', 'ONLINE', 'Marcus Lee',
     'https://files.catbox.moe/r0fp1e.jpg', 'Technology makes the world spin.',
     '2023-07-02 12:33:00'),

    ('pixelPainter', 'pixel@artmail.com', 'OFFLINE', 'Clara Foster',
     'https://files.catbox.moe/itxkv7.jpeg', 'Digital artist & illustrator.',
     '2020-05-21 18:17:00'),

    ('chefMode', 'cook@kitchenmail.com', 'ONLINE', 'Gordon Miles',
     'https://files.catbox.moe/gasaty.jpg', 'Cooking food & causing chaos.',
     '2024-08-18 11:22:00'),

    ('wanderlust92', 'travel92@gmail.com', 'ONLINE', 'Sophia Raymond',
     'https://files.catbox.moe/hq3ys9.jpeg', 'Traveling the world with a backpack.',
     '2019-02-10 10:12:00'),

    ('zenGarden', 'zen@garden.com', 'OFFLINE', 'Oliver Bennett',
     'https://files.catbox.moe/xevjaf.png', 'Peace, nature, and quiet.',
     '2022-04-01 16:45:00'),

    ('coffeeQueen', 'coffee@brew.com', 'ONLINE', 'Mia Collins',
     'https://files.catbox.moe/r0fp1e.jpg', 'Caffeine is my personality.',
     '2023-10-04 09:05:00'),

    ('smartCookie', 'cookie@smart.com', 'ONLINE', 'Henry Dalton',
     'https://files.catbox.moe/itxkv7.jpeg', 'Smarter than your average snack.',
     '2021-11-12 13:56:00'),

    ('whisperWind', 'wind@forest.com', 'OFFLINE', 'Ava Rivers',
     'https://files.catbox.moe/gasaty.jpg', 'Forest wanderer and writer.',
     '2020-01-15 08:33:00'),

    ('sunriseSoul', 'soul@sunrise.com', 'ONLINE', 'Daniel Cross',
     'https://files.catbox.moe/hq3ys9.jpeg', 'Mornings make me feel alive.',
     '2022-12-01 07:11:00'),

    ('midnightCoder', 'coder@nightlabs.com', 'ONLINE', 'Emily Thornton',
     'https://files.catbox.moe/xevjaf.png', 'Living my best life at 3AM.',
     '2024-02-22 01:45:00'),

    ('stormChaser', 'storm@weatherhub.com', 'OFFLINE', 'Ethan Chase',
     'https://files.catbox.moe/r0fp1e.jpg', 'Chasing storms for fun.',
     '2021-04-19 14:29:00'),

    ('happyHippo', 'hippo@zoolife.com', 'ONLINE', 'Chloe Hamilton',
     'https://files.catbox.moe/itxkv7.jpeg', 'I like hippos. That is all.',
     '2019-09-07 17:05:00'),

    ('urbanDancer', 'dance@citybeats.com', 'OFFLINE', 'Jason Moore',
     'https://files.catbox.moe/gasaty.jpg', 'Street dancer and rhythm addict.',
     '2020-06-25 20:30:00'),

    ('vintageVibes', 'vibes@retro.com', 'ONLINE', 'Sarah Ward',
     'https://files.catbox.moe/hq3ys9.jpeg', 'Old soul, vintage style.',
     '2023-03-14 12:48:00'),

    ('quietStorm', 'quiet@storm.com', 'ONLINE', 'Benjamin Reed',
     'https://files.catbox.moe/xevjaf.png', 'Soft-spoken but powerful.',
     '2024-07-08 15:55:00'),

    ('blueJay', 'jay@birds.com', 'OFFLINE', 'Lily Carter',
     'https://files.catbox.moe/r0fp1e.jpg', 'Bird lover & amateur photographer.',
     '2021-01-19 11:13:00'),

    ('ironWill', 'iron@strongmail.com', 'ONLINE', 'Logan Barrett',
     'https://files.catbox.moe/itxkv7.jpeg', 'Mind over matter.',
     '2022-10-27 19:22:00'),

    ('pianoDreams', 'piano@musicmail.com', 'ONLINE', 'Isabella Lawrence',
     'https://files.catbox.moe/gasaty.jpg', 'Music speaks louder than words.',
     '2025-01-03 16:41:00'),

    ('maple_mike', 'mike@outlook.com', 'ONLINE', 'Michael Adams',
     'https://files.catbox.moe/hq3ys9.jpeg', 'Coffee lover and morning jogger.',
     '2023-07-14 08:17:00'),

    ('ravenwriter', 'raven@writers.com', 'OFFLINE', 'Raven Winters',
     'https://files.catbox.moe/r0fp1e.jpg', 'Poet, blogger, and smoothie enthusiast.',
     '2022-02-25 14:55:00'),

    ('tech_nova', 'nova@techmail.com', 'ONLINE', 'Nova Carter',
     'https://files.catbox.moe/xevjaf.png', 'Building software one bug at a time.',
     '2024-09-11 11:33:00'),

    ('wanderer_j', 'jay@travelers.net', 'OFFLINE', 'Jay Morrison',
     'https://files.catbox.moe/gasaty.jpg', 'Travel addict. Amateur photographer.',
     '2021-11-20 20:05:00');

-- ---------------------------------
-- RELATIONSHIPS FOR USERS
-- ---------------------------------

INSERT INTO relationships (sender_id, receiver_id, status, timestamp)
VALUES
    -- ACCEPTED FRIENDSHIPS
    (10, 11, 'ACCEPTED', '2023-01-12 10:14:00'),
    (12, 13, 'ACCEPTED', '2022-09-22 14:40:00'),
    (14, 15, 'ACCEPTED', '2024-02-03 08:22:00'),
    (16, 17, 'ACCEPTED', '2023-10-09 11:00:00'),
    (18, 19, 'ACCEPTED', '2022-06-18 16:35:00'),
    (20, 21, 'ACCEPTED', '2021-11-25 09:55:00'),
    (22, 23, 'ACCEPTED', '2024-07-29 12:44:00'),
    (24, 25, 'ACCEPTED', '2021-04-02 19:20:00'),
    (26, 27, 'ACCEPTED', '2023-05-11 09:38:00'),
    (28, 29, 'ACCEPTED', '2024-03-07 14:51:00'),

    -- PENDING FRIEND REQUESTS
    (10, 12, 'PENDING', '2023-08-01 17:13:00'),
    (11, 14, 'PENDING', '2023-12-30 09:41:00'),
    (13, 16, 'PENDING', '2024-01-14 13:10:00'),
    (15, 18, 'PENDING', '2022-08-23 10:33:00'),
    (17, 20, 'PENDING', '2021-03-12 15:28:00'),
    (19, 22, 'PENDING', '2022-05-19 08:44:00'),
    (21, 24, 'PENDING', '2024-09-02 18:31:00'),
    (23, 26, 'PENDING', '2023-02-17 11:22:00'),
    (25, 28, 'PENDING', '2024-10-12 16:45:00'),
    (27, 29, 'PENDING', '2022-07-19 19:40:00'),

    -- BLOCKED RELATIONSHIPS
    (10, 13, 'BLOCKED', '2021-05-03 13:27:00'),
    (12, 15, 'BLOCKED', '2019-12-17 20:10:00'),
    (14, 17, 'BLOCKED', '2022-01-07 11:49:00'),
    (16, 19, 'BLOCKED', '2023-02-14 22:01:00'),
    (18, 21, 'BLOCKED', '2024-06-12 07:30:00'),
    (20, 23, 'BLOCKED', '2021-09-09 16:12:00'),
    (22, 25, 'BLOCKED', '2022-04-28 12:15:00'),
    (24, 26, 'BLOCKED', '2023-11-04 17:09:00'),
    (26, 29, 'BLOCKED', '2024-01-20 08:44:00'),
    (28, 27, 'BLOCKED', '2020-03-02 21:33:00');
