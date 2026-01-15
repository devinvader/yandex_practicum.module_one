-- Тестовые данные для интеграционного тестирования

-- Удаление
DELETE FROM posts;
DELETE FROM tags;
-- Инициализация
-- Создание тестовых тегов
INSERT INTO tags (id, name) VALUES
(1, 'новости'),
(2, 'подкасты'),
(3, 'игры'),
(4, 'музыка');

-- Создание тестовых постов
INSERT INTO posts (id, title, text, likes_count) VALUES
(1, 'Пост с новостями', 'Очень короткий текст', 0),
(2, 'Пост с подкастом', 'Lorem ipsum dolor sit amet, consectetuer adipiscing elit. Aenean commodo ligula eget dolor. Aenean massa. Cum sociis natoque penatibus et magnis dis parturient montes, nascetur ridiculus mus. Donec quam felis, ultricies nec, pellentesque eu, pretium quis, sem. Nulla consequat massa quis enim. Donec pede justo, fringilla vel, aliquet nec, vulputate eget, arcu. In enim justo, rhoncus ut, imperdiet a, venenatis vitae, justo. Nullam dictum felis eu pede mollis pretium. Integer tincidunt. Cras dapibus. Vivamus elementum semper nisi. Aenean vulputate eleifend tellus. Aenean leo ligula, porttitor eu, consequat vitae, eleifend ac, enim. Aliquam lorem ante, dapibus in, viverra quis, feugiat a, tellus. Phasellus viverra nulla ut metus varius laoreet. Quisque rutrum. Aenean imperdiet. Etiam ultricies nisi vel augue. Curabitur ullamcorper ultricies nisi. Nam eget dui. Etiam rhoncus. Maecenas tempus, tellus eget condimentum rhoncus, sem quam semper libero, sit amet adipiscing sem neque sed ipsum. Nam quam nunc, blandit vel, luctus pulvinar, hendrerit id, lorem. Maecenas nec odio et ante tincidunt tempus. Donec vitae sapien ut libero venenatis faucibus. Nullam quis ante. Etiam sit amet orci eget', 5),
(3, 'Пост с морями', 'Нет тегов', 15),
(4, 'Есть теги, но они чем-то похожи', 'Есть теги, один схожий, а другой нет', 15),
(5, 'Пост с 3 тегами', 'Есть аж 3 тега', 150);

-- Связывание постов с тегами
INSERT INTO posts_tags (post_id, tag_id) VALUES
(1, 1),
(1, 3),
(4, 2),
(4, 3),
(5, 1),
(5, 2),
(5, 3),
(2, 2);

-- Создание тестовых комментариев
INSERT INTO comments (id, post_id, text) VALUES
(1, 1, 'Я знаю 10 фактов про тебя: 1. ты читаешь этот текст, 2. ты ревьюишь этот код...!'),
(2, 1, 'Тест'),
(3, 2, 'Ещё один коммент');

-- Создание тестовых изображений
INSERT INTO images (post_id, image_data) VALUES
(1, X'FFD8');

-- Установка следующего значения последовательности для автоинкремента
ALTER TABLE posts ALTER COLUMN id RESTART WITH 6;
ALTER TABLE comments ALTER COLUMN id RESTART WITH 4;
ALTER TABLE tags ALTER COLUMN id RESTART WITH 5;
ALTER TABLE images ALTER COLUMN id RESTART WITH 2;
