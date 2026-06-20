-- 修改 notes 字段类型为 TEXT 以支持长文本
ALTER TABLE workout MODIFY COLUMN notes TEXT;
ALTER TABLE sleep_record MODIFY COLUMN notes TEXT;
ALTER TABLE food_record MODIFY COLUMN notes TEXT;
