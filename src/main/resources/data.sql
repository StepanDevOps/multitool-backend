-- Инициализация тестовых категорий
INSERT INTO categories (id, name) VALUES
(1, 'utilities'),
(2, 'productivity'),
(3, 'entertainment'),
(4, 'weather'),
(5, 'health'),
(6, 'social')
ON CONFLICT (id) DO NOTHING;

-- Инициализация тестового пользователя (пароль: password123)
-- Hash: $2a$10$dXJ3SLh7UFemMHzIfjSDcuJvlKJa8TKu4C5PlG.Zv2V7d9yz.Czi
INSERT INTO users (id, username, email, password_hash, created_at) VALUES
(1, 'admin', 'admin@example.com', '$2a$10$dXJ3SLh7UFemMHzIfjSDcuJvlKJa8TKu4C5PlG.Zv2V7d9yz.Czi', NOW())
ON CONFLICT (id) DO NOTHING;

-- Инициализация примера расширения
INSERT INTO extensions (id, name, description, detailed_description, author_id, version, extension_path, downloads, rating, created_at, updated_at) VALUES
(1, 'Calculator', 'Advanced calculator with history', '# Calculator\n\nAdvanced calculator with full functionality', 1, '1.0.0', NULL, 0, 0.0, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Связь расширения с категориями
INSERT INTO extension_category_cross_ref (extension_id, category_id) VALUES
(1, 1), (1, 2)
ON CONFLICT (extension_id, category_id) DO NOTHING;

