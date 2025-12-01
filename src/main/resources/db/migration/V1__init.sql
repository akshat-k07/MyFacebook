-- Disable foreign key checks temporarily to allow dropping/creating tables in any order
SET FOREIGN_KEY_CHECKS = 0;

-- --------------------------------------------------------
-- Table Structure: users
-- --------------------------------------------------------
DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `status` ENUM('ONLINE', 'OFFLINE', 'BANNED') DEFAULT 'OFFLINE',
  `full_name` VARCHAR(100),
  `avatar` VARCHAR(255),
  `bio` TEXT,
  `created_at` DATETIME,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `username` (`username`),
  KEY `idx_user_status` (`status`),     -- Speed up "Find Online Users"
  KEY `idx_user_name` (`full_name`)    -- Speed up "Search for people"
);

-- --------------------------------------------------------
-- Table Structure: posts
-- --------------------------------------------------------
DROP TABLE IF EXISTS `posts`;

CREATE TABLE `posts` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `content` TEXT,
  `created_at` DATETIME,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  KEY `idx_posts_created_at` (`created_at`) -- Speed up "News Feed" sorting
);

-- --------------------------------------------------------
-- Table Structure: comments
-- --------------------------------------------------------
DROP TABLE IF EXISTS `comments`;

CREATE TABLE `comments` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `post_id` INT NOT NULL,
  `user_id` INT NOT NULL,
  `comment` TEXT,
  `created_at` DATETIME,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`post_id`) REFERENCES `posts`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  KEY `idx_comments_created_at` (`created_at`) -- Speed up comment sorting
);

-- --------------------------------------------------------
-- Table Structure: relationships
-- --------------------------------------------------------
DROP TABLE IF EXISTS `relationships`;

CREATE TABLE `relationships` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `sender_id` INT NOT NULL,
  `receiver_id` INT NOT NULL,
  `status` ENUM('PENDING', 'ACCEPTED', 'BLOCKED') DEFAULT 'PENDING',
  `created_at` DATETIME,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`sender_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`receiver_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `unique_interaction` (`sender_id`, `receiver_id`),
  KEY `idx_rel_status` (`status`) -- Speed up "Show Pending Requests"
);

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- --------------------------------------------------------
-- Seed Data: users
-- --------------------------------------------------------
INSERT INTO `users` (`id`, `username`, `email`, `password`, `status`, `full_name`, `avatar`, `bio`, `created_at`) VALUES
(1, 'Watte', 'test@testing.com', 'test123', 'OFFLINE', 'Richard Watterson', 'https://files.catbox.moe/hq3ys9.jpeg', 'Travel, Food, Photography', '2020-09-01 10:37:00'),
(2, 'DL123', '123@gmail.com', 'p@ssword', 'ONLINE', 'David Lowe', 'https://files.catbox.moe/xevjaf.png', 'Based in New York', '2024-01-02 09:15:00'),
(3, 'jimmy19', 'hello@outlook.com', 'mypet', 'ONLINE', 'Jimbob Bobjim', 'https://files.catbox.moe/r0fp1e.jpg', 'My dog runs this account', '2017-12-02 12:27:00'),
(4, 'AIR_BENDER_SWAG', 'stuff@stuff.com', '\'@pple!\'', 'BANNED', 'Air Bender', 'https://files.catbox.moe/itxkv7.jpeg', 'Good vibes only :)', '2025-12-04 18:42:00'),
(5, 'snapje', 'todo@.outlook.com', 'streetName', 'OFFLINE', 'John Smith', 'https://files.catbox.moe/gasaty.jpg', 'Life Coach and Best Selling Author', '2021-08-02 17:11:00');

-- --------------------------------------------------------
-- Seed Data: posts
-- --------------------------------------------------------
INSERT INTO `posts` (`id`, `content`, `user_id`, `created_at`) VALUES
(1, 'hello acebook', 1, '2017-12-01 15:38:00'),
(2, 'this site sucks', 3, '2018-12-01 15:41:00'),
(3, 'this site is actually quite cool', 4, '2025-12-01 15:42:00'),
(4, 'I bought an overpriced quesadilla', 1, '2021-12-01 15:42:00'),
(5, 'Improve the webite', 2, '2024-12-01 15:43:00');

-- --------------------------------------------------------
-- Seed Data: comments
-- --------------------------------------------------------
INSERT INTO `comments` (`id`, `post_id`, `user_id`, `comment`, `created_at`) VALUES
(1, 2, 4, 'This post sucks. DELETE IT NOW!!!', '2021-12-02 15:37:00'),
(2, 1, 5, 'Great photos!', '2025-12-03 18:20:00'),
(3, 1, 1, 'OOoo where is this?', '2023-12-01 10:10:00'),
(4, 3, 1, 'Well said.', '2025-12-16 11:37:00'),
(5, 4, 4, 'I HATE YOU!', '2020-12-30 03:41:00');

-- --------------------------------------------------------
-- Seed Data: relationships
-- --------------------------------------------------------
INSERT INTO `relationships` (`id`, `sender_id`, `receiver_id`, `status`, `created_at`) VALUES
(1, 2, 1, 'ACCEPTED', '2016-08-07 01:23:00'),
(2, 4, 5, 'ACCEPTED', '2019-05-05 13:04:00'),
(3, 5, 3, 'BLOCKED', '2022-03-24 23:45:00'),
(4, 3, 2, 'PENDING', '2021-06-07 13:37:00'),
(5, 3, 4, 'PENDING', '2025-03-01 14:11:00');