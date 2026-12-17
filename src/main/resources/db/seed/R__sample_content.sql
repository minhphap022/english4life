-- Sample content for the dev profile. Safe to run many times.
-- Lessons are inserted as DRAFT (the column default). Publishing them through
-- the API is what generates the audio.

INSERT INTO topics (level, slug, title, display_order)
VALUES ('A1', 'everyday-communication', 'Everyday communication', 1)
ON CONFLICT (level, slug) DO NOTHING;

INSERT INTO lessons (topic_id, title, display_order)
SELECT t.id, v.title, v.display_order
FROM topics t
CROSS JOIN (VALUES
    ('Greetings and introductions', 1),
    ('At a cafe', 2),
    ('Asking for help', 3)
) AS v(title, display_order)
WHERE t.level = 'A1'
  AND t.slug = 'everyday-communication'
  AND NOT EXISTS (
    SELECT 1 FROM lessons l
    WHERE l.topic_id = t.id AND l.title = v.title
);

INSERT INTO sentences (lesson_id, position, text_en, meaning_vi)
SELECT l.id, v.position, v.text_en, v.meaning_vi
FROM (VALUES
    ('Greetings and introductions', 1, 'Hello, my name is Anna.', 'Xin chào, tên tôi là Anna.'),
    ('Greetings and introductions', 2, 'Nice to meet you.', 'Rất vui được gặp bạn.'),
    ('Greetings and introductions', 3, 'How are you today?', 'Hôm nay bạn thế nào?'),
    ('Greetings and introductions', 4, 'I am fine, thank you.', 'Tôi khỏe, cảm ơn bạn.'),
    ('Greetings and introductions', 5, 'Where are you from?', 'Bạn đến từ đâu?'),
    ('Greetings and introductions', 6, 'I am from Vietnam.', 'Tôi đến từ Việt Nam.'),
    ('Greetings and introductions', 7, 'What do you do?', 'Bạn làm nghề gì?'),
    ('Greetings and introductions', 8, 'I am a student.', 'Tôi là sinh viên.'),

    ('At a cafe', 1, 'Hello, can I help you?', 'Xin chào, tôi có thể giúp gì cho bạn?'),
    ('At a cafe', 2, 'I would like a coffee, please.', 'Cho tôi một ly cà phê.'),
    ('At a cafe', 3, 'Do you want milk or sugar?', 'Bạn muốn sữa hay đường?'),
    ('At a cafe', 4, 'Just milk, please.', 'Chỉ sữa thôi, làm ơn.'),
    ('At a cafe', 5, 'Is it for here or to go?', 'Dùng tại đây hay mang đi?'),
    ('At a cafe', 6, 'It is to go, please.', 'Mang đi, làm ơn.'),
    ('At a cafe', 7, 'How much is it?', 'Cái này bao nhiêu tiền?'),
    ('At a cafe', 8, 'Here is your coffee.', 'Cà phê của bạn đây.'),

    ('Asking for help', 1, 'Excuse me, can you help me?', 'Xin lỗi, bạn có thể giúp tôi không?'),
    ('Asking for help', 2, 'I do not understand.', 'Tôi không hiểu.'),
    ('Asking for help', 3, 'Please speak more slowly.', 'Làm ơn nói chậm hơn.'),
    ('Asking for help', 4, 'Can you say that again?', 'Bạn có thể nói lại được không?'),
    ('Asking for help', 5, 'Where is the bus stop?', 'Trạm xe buýt ở đâu?'),
    ('Asking for help', 6, 'It is near the bank.', 'Nó ở gần ngân hàng.'),
    ('Asking for help', 7, 'Thank you very much.', 'Cảm ơn bạn rất nhiều.'),
    ('Asking for help', 8, 'You are welcome.', 'Không có gì.')
) AS v(lesson_title, position, text_en, meaning_vi)
JOIN topics t  ON t.level = 'A1' AND t.slug = 'everyday-communication'
JOIN lessons l ON l.topic_id = t.id AND l.title = v.lesson_title
ON CONFLICT (lesson_id, position) DO NOTHING;