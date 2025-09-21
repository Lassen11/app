-- Пошаговое создание таблиц в Supabase
-- Выполняйте команды по одной в Supabase SQL Editor

-- ШАГ 1: Создание таблицы транзакций
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    amount DECIMAL(10,2) NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    date TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    is_voice_input BOOLEAN DEFAULT FALSE,
    user_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ШАГ 2: Создание таблицы категорий
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    icon VARCHAR(50),
    color VARCHAR(20),
    user_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ШАГ 3: Создание индексов
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_type ON transactions(type);
CREATE INDEX idx_transactions_date ON transactions(date);
CREATE INDEX idx_categories_user_id ON categories(user_id);
CREATE INDEX idx_categories_type ON categories(type);

-- ШАГ 4: Включение RLS
ALTER TABLE transactions ENABLE ROW LEVEL SECURITY;
ALTER TABLE categories ENABLE ROW LEVEL SECURITY;

-- ШАГ 5: Создание RLS политик для транзакций
CREATE POLICY "Users can view own transactions" ON transactions
    FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own transactions" ON transactions
    FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update own transactions" ON transactions
    FOR UPDATE USING (auth.uid() = user_id);

CREATE POLICY "Users can delete own transactions" ON transactions
    FOR DELETE USING (auth.uid() = user_id);

-- ШАГ 6: Создание RLS политик для категорий
CREATE POLICY "Users can view own categories" ON categories
    FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own categories" ON categories
    FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update own categories" ON categories
    FOR UPDATE USING (auth.uid() = user_id);

CREATE POLICY "Users can delete own categories" ON categories
    FOR DELETE USING (auth.uid() = user_id);

-- ШАГ 7: Создание функции для автоматического заполнения user_id
CREATE OR REPLACE FUNCTION handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
    NEW.user_id = auth.uid();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- ШАГ 8: Создание триггеров
CREATE TRIGGER on_transaction_created
    BEFORE INSERT ON transactions
    FOR EACH ROW EXECUTE FUNCTION handle_new_user();

CREATE TRIGGER on_category_created
    BEFORE INSERT ON categories
    FOR EACH ROW EXECUTE FUNCTION handle_new_user();

-- ШАГ 9: Вставка базовых категорий
INSERT INTO categories (name, type, icon, color, user_id) VALUES
('Зарплата', 'INCOME', '💰', '#4CAF50', NULL),
('Фриланс', 'INCOME', '💻', '#2196F3', NULL),
('Инвестиции', 'INCOME', '📈', '#FF9800', NULL),
('Подарки', 'INCOME', '🎁', '#E91E63', NULL),
('Продажи', 'INCOME', '🛒', '#9C27B0', NULL),
('Пенсия', 'INCOME', '👴', '#607D8B', NULL),
('Стипендия', 'INCOME', '🎓', '#00BCD4', NULL),
('Другое', 'INCOME', '💵', '#795548', NULL),
('Продукты', 'EXPENSE', '🛒', '#4CAF50', NULL),
('Транспорт', 'EXPENSE', '🚗', '#2196F3', NULL),
('Жилье', 'EXPENSE', '🏠', '#FF9800', NULL),
('Развлечения', 'EXPENSE', '🎬', '#E91E63', NULL),
('Здоровье', 'EXPENSE', '🏥', '#F44336', NULL),
('Одежда', 'EXPENSE', '👕', '#9C27B0', NULL),
('Образование', 'EXPENSE', '📚', '#3F51B5', NULL),
('Связь', 'EXPENSE', '📱', '#00BCD4', NULL),
('Коммунальные', 'EXPENSE', '⚡', '#FFC107', NULL),
('Рестораны', 'EXPENSE', '🍽️', '#FF5722', NULL),
('Другое', 'EXPENSE', '💸', '#795548', NULL);

-- ШАГ 10: Проверка создания таблиц
SELECT 'Tables created successfully!' as status;
SELECT tablename FROM pg_tables WHERE schemaname = 'public' AND tablename IN ('transactions', 'categories');
