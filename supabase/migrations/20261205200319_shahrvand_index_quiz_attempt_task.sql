-- Cover the task foreign key used when the quiz catalog is updated.
create index if not exists shahrvand_daily_quiz_attempts_task_id_idx
    on private.shahrvand_daily_quiz_attempts (task_id);
