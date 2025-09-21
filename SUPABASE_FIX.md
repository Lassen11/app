# 🔧 Исправление ошибки Supabase

## Проблема
```
ERROR: 42883: function current_user_id() does not exist
HINT: No function matches the given name and argument types.
```

## Причина
В оригинальной схеме была ссылка на несуществующую функцию `current_user_id()`. Supabase использует встроенную функцию `auth.uid()` для получения ID текущего пользователя.

## Решение

### 1. Выполните исправленную схему
Используйте файл `supabase_schema_fixed.sql` вместо оригинального `supabase_schema.sql`.

### 2. Основные изменения:

**Было (неправильно):**
```sql
-- Неправильная ссылка на несуществующую функцию
CREATE POLICY "Users can view own transactions" ON transactions
    FOR SELECT USING (auth.uid()::text = user_id);
```

**Стало (правильно):**
```sql
-- Правильное использование auth.uid() напрямую
CREATE POLICY "Users can view own transactions" ON transactions
    FOR SELECT USING (auth.uid() = user_id);
```

### 3. Ключевые исправления:

1. **Тип данных user_id**: Изменен с `VARCHAR(255)` на `UUID` с ссылкой на `auth.users(id)`
2. **RLS политики**: Убраны лишние приведения типов `::text`
3. **Триггеры**: Обновлены для работы с UUID
4. **Базовые категории**: Установлен `user_id = NULL` (будут создаваться для каждого пользователя)

### 4. Пошаговое исправление:

1. **Войдите в Supabase Dashboard**
2. **Перейдите в SQL Editor**
3. **Выполните команды из `supabase_schema_fixed.sql`**:
   ```sql
   -- Удаляем старые политики
   DROP POLICY IF EXISTS "Users can view own transactions" ON transactions;
   -- ... остальные команды
   ```

4. **Проверьте результат**:
   ```sql
   -- Проверяем что политики созданы
   SELECT * FROM pg_policies WHERE tablename = 'transactions';
   ```

### 5. Альтернативный способ (если нужно сохранить VARCHAR):

Если по каким-то причинам нужно сохранить тип `VARCHAR` для `user_id`, используйте:

```sql
-- Политики с приведением типов
CREATE POLICY "Users can view own transactions" ON transactions
    FOR SELECT USING (auth.uid()::text = user_id);
```

### 6. Проверка работы:

После исправления проверьте:

1. **Создание транзакции**:
   ```sql
   INSERT INTO transactions (amount, category, type, description) 
   VALUES (100.00, 'Продукты', 'EXPENSE', 'Тестовая транзакция');
   ```

2. **Проверка user_id**:
   ```sql
   SELECT user_id, amount, category FROM transactions;
   ```

3. **Проверка RLS**:
   - Войдите под разными пользователями
   - Убедитесь что каждый видит только свои данные

## Дополнительные рекомендации:

1. **Всегда используйте `auth.uid()`** вместо самописных функций
2. **Проверяйте типы данных** - UUID для user_id более эффективен
3. **Тестируйте RLS политики** с разными пользователями
4. **Используйте Supabase Auth** для управления пользователями

## Если ошибка повторяется:

1. Убедитесь что выполнили все команды из `supabase_schema_fixed.sql`
2. Проверьте что RLS включен: `ALTER TABLE transactions ENABLE ROW LEVEL SECURITY;`
3. Убедитесь что пользователь аутентифицирован в Supabase
4. Проверьте логи Supabase на наличие других ошибок
