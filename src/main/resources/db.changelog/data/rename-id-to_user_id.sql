DO  $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'users'
          AND column_name = 'user_id'
    ) THEN
        -- Выполнение каких-то действий, например, создание колонки
alter table users
    rename column id to user_id;
END IF;
END $$;