INSERT INTO messages (sender_id, recipient_id, message, timestamp) VALUES
-- Conversation 1: User 1 & 2 making lunch plans
(1, 2, 'Hey, are you free for lunch?', '2025-12-11 11:30:00'),
(2, 1, 'Yeah, just finishing a call.', '2025-12-11 11:31:15'),
(1, 2, 'Thinking about that taco place.', '2025-12-11 11:31:45'),
(2, 1, 'Sounds good. Meet you in 10?', '2025-12-11 11:32:10'),
(1, 2, 'Perfect. See ya.', '2025-12-11 11:32:30'),

-- Conversation 2: User 3 & 4 debugging code
(3, 4, 'Did you push the latest commit?', '2025-12-11 13:15:00'),
(4, 3, 'Not yet, fixing a bug in auth.', '2025-12-11 13:16:20'),
(3, 4, 'Okay, let me know when it is live.', '2025-12-11 13:16:55'),
(4, 3, 'Will do. Give me 20 mins.', '2025-12-11 13:17:10'),
(3, 4, 'Cool, I will review it then.', '2025-12-11 13:17:45'),

-- Conversation 3: User 2 & 5 discussing sports
(5, 2, 'Yo, did you see the game last night?', '2025-12-11 09:30:00'),
(2, 5, 'Missed it. Was it good?', '2025-12-11 09:35:12'),
(5, 2, 'Insane ending. You gotta watch the highlights.', '2025-12-11 09:36:05'),
(2, 5, 'I will check it out later.', '2025-12-11 09:37:00'),

-- Conversation 4: User 1 & 3 scheduling a meeting
(1, 3, 'Can we reschedule the sync?', '2025-12-11 14:00:00'),
(3, 1, 'Sure, is 4pm okay?', '2025-12-11 14:05:22'),
(1, 3, '4pm works for me.', '2025-12-11 14:06:10'),
(3, 1, 'Great, sending invite now.', '2025-12-11 14:06:45'),

-- Conversation 5: User 4 & 5 small talk
(4, 5, 'Coming to the office tomorrow?', '2025-12-11 16:45:00'),
(5, 4, 'Nah, working remote.', '2025-12-11 16:46:30'),
(4, 5, 'Lucky. Traffic was bad today.', '2025-12-11 16:47:15'),

-- Random scatter messages to hit 25 total
(1, 5, 'Happy Birthday! 🎉', '2025-12-11 08:15:00'),
(5, 1, 'Thanks!!', '2025-12-11 08:20:00'),
(2, 3, 'Where is the documentation?', '2025-12-11 15:10:00'),
(3, 2, 'Check the shared drive.', '2025-12-11 15:12:30'),
(2, 4, 'lol okay', '2025-12-11 15:20:00');