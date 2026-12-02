create schema if not exists extensions;
create extension if not exists pg_trgm with schema extensions;
create index if not exists shahrvand_food_name_tg_trgm_idx on public.shahrvand_food_catalog using gin (name_tg extensions.gin_trgm_ops) where is_active;
create index if not exists shahrvand_food_name_ru_trgm_idx on public.shahrvand_food_catalog using gin (name_ru extensions.gin_trgm_ops) where is_active;
create index if not exists shahrvand_food_name_en_trgm_idx on public.shahrvand_food_catalog using gin (name_en extensions.gin_trgm_ops) where is_active;
create index if not exists shahrvand_recipe_ingredients_food_idx on public.shahrvand_recipe_ingredients(food_id);