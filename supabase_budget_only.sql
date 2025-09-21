-- Создание только новых таблиц для бюджета
-- Выполните этот код в Supabase SQL Editor

-- Создаем таблицу бюджетов
CREATE TABLE IF NOT EXISTS budgets (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(100) NOT NULL,
    budget_amount DECIMAL(10,2) NOT NULL,
    spent_amount DECIMAL(10,2) DEFAULT 0,
    period VARCHAR(20) NOT NULL CHECK (period IN ('DAILY', 'WEEKLY', 'MONTHLY', 'QUARTERLY', 'YEARLY')),
    start_date TIMESTAMP WITH TIME ZONE NOT NULL,
    end_date TIMESTAMP WITH TIME ZONE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    color VARCHAR(20) DEFAULT '#4CAF50',
    icon VARCHAR(10) DEFAULT '💰',
    user_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Создаем таблицу категорий бюджета
CREATE TABLE IF NOT EXISTS budget_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE', 'SAVINGS')),
    icon VARCHAR(10) DEFAULT '💰',
    color VARCHAR(20) DEFAULT '#4CAF50',
    is_default BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    user_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Включаем RLS для новых таблиц
ALTER TABLE budgets ENABLE ROW LEVEL SECURITY;
ALTER TABLE budget_categories ENABLE ROW LEVEL SECURITY;

-- Создаем RLS политики для новых таблиц
CREATE POLICY "Enable all for authenticated users" ON budgets
    FOR ALL USING (auth.uid() = user_id);

CREATE POLICY "Enable all for authenticated users" ON budget_categories
    FOR ALL USING (auth.uid() = user_id);

-- Проверяем создание
SELECT 'Budget tables created!' as status;
