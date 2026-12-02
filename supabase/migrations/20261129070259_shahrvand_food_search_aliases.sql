-- Search aliases let people find common foods in Tajik, Russian and English.
-- The catalogue remains in Postgres; aliases are tiny lookup metadata, not app assets.

create table if not exists public.shahrvand_food_aliases (
  id bigint generated always as identity primary key,
  food_id text not null references public.shahrvand_food_catalog(id) on delete cascade,
  alias text not null check (length(trim(alias)) between 1 and 120),
  language text not null check (language in ('tg','ru','en')),
  created_at timestamptz not null default now(),
  unique (food_id, alias, language)
);

alter table public.shahrvand_food_aliases enable row level security;
revoke all on public.shahrvand_food_aliases from anon, authenticated, public;

create index if not exists shahrvand_food_aliases_alias_lower_idx
  on public.shahrvand_food_aliases (lower(alias));
create index if not exists shahrvand_food_aliases_food_id_idx
  on public.shahrvand_food_aliases (food_id);

insert into public.shahrvand_food_aliases (food_id, alias, language)
select f.id, a.alias, a.language
from (values
  ('Apple','себ','tg'),('Apple','яблоко','ru'),('Apple','apple','en'),
  ('Banana','банан','tg'),('Banana','банан','ru'),('Banana','banana','en'),
  ('Apricot','зардолу','tg'),('Apricot','абрикос','ru'),('Apricot','apricot','en'),
  ('Grapes','ангур','tg'),('Grapes','виноград','ru'),('Grapes','grape','en'),
  ('Pomegranate','анор','tg'),('Pomegranate','гранат','ru'),('Pomegranate','pomegranate','en'),
  ('Pear','нок','tg'),('Pear','груша','ru'),('Pear','pear','en'),
  ('Peach','шафтолу','tg'),('Peach','персик','ru'),('Peach','peach','en'),
  ('Watermelon','тарбуз','tg'),('Watermelon','арбуз','ru'),('Watermelon','watermelon','en'),
  ('Cantaloupe','харбуза','tg'),('Cantaloupe','дыня','ru'),('Cantaloupe','melon','en'),
  ('Orange','афлесун','tg'),('Orange','апельсин','ru'),('Orange','orange','en'),
  ('Tomato','помидор','tg'),('Tomato','помидор','ru'),('Tomato','tomato','en'),
  ('Cucumber','бодиринг','tg'),('Cucumber','огурец','ru'),('Cucumber','cucumber','en'),
  ('Potato','картошка','tg'),('Potato','картофель','ru'),('Potato','potato','en'),
  ('Onion','пиёз','tg'),('Onion','лук','ru'),('Onion','onion','en'),
  ('Carrot','сабзӣ','tg'),('Carrot','морковь','ru'),('Carrot','carrot','en'),
  ('Cabbage','карам','tg'),('Cabbage','капуста','ru'),('Cabbage','cabbage','en'),
  ('Eggplant','бодинҷон','tg'),('Eggplant','баклажан','ru'),('Eggplant','eggplant','en'),
  ('Bell Pepper','қаламфури булғорӣ','tg'),('Bell Pepper','болгарский перец','ru'),('Bell Pepper','bell pepper','en'),
  ('Spinach','исфаноҷ','tg'),('Spinach','шпинат','ru'),('Spinach','spinach','en'),
  ('Garlic','сир','tg'),('Garlic','чеснок','ru'),('Garlic','garlic','en'),
  ('Rice','биринҷ','tg'),('Rice','рис','ru'),('Rice','rice','en'),
  ('White Rice (Cooked)','биринҷи пухта','tg'),('White Rice (Cooked)','рис варёный','ru'),('White Rice (Cooked)','cooked rice','en'),
  ('Brown Rice (Raw)','биринҷи қаҳваранг','tg'),('Brown Rice (Raw)','бурый рис','ru'),('Brown Rice (Raw)','brown rice','en'),
  ('Chicken Breast','синаи мурғ','tg'),('Chicken Breast','куриная грудка','ru'),('Chicken Breast','chicken breast','en'),
  ('Beef','гӯшти гов','tg'),('Beef','говядина','ru'),('Beef','beef','en'),
  ('Lamb','гӯшти гӯсфанд','tg'),('Lamb','баранина','ru'),('Lamb','lamb','en'),
  ('Egg','тухм','tg'),('Egg','яйцо','ru'),('Egg','egg','en'),
  ('Milk','шир','tg'),('Milk','молоко','ru'),('Milk','milk','en'),
  ('Yogurt','ҷурғот','tg'),('Yogurt','йогурт','ru'),('Yogurt','yogurt','en'),
  ('Kefir','кефир','tg'),('Kefir','кефир','ru'),('Kefir','kefir','en'),
  ('Butter','равғани маска','tg'),('Butter','сливочное масло','ru'),('Butter','butter','en'),
  ('Sunflower Oil','равғани офтобпараст','tg'),('Sunflower Oil','подсолнечное масло','ru'),('Sunflower Oil','sunflower oil','en'),
  ('Olive Oil','равғани зайтун','tg'),('Olive Oil','оливковое масло','ru'),('Olive Oil','olive oil','en'),
  ('Lentils','наск','tg'),('Lentils','чечевица','ru'),('Lentils','lentils','en'),
  ('Chickpeas','нахӯд','tg'),('Chickpeas','нут','ru'),('Chickpeas','chickpeas','en'),
  ('Beans','лӯбиё','tg'),('Beans','фасоль','ru'),('Beans','beans','en'),
  ('Oats','ҷави русӣ','tg'),('Oats','овсянка','ru'),('Oats','oats','en'),
  ('Bread','нон','tg'),('Bread','хлеб','ru'),('Bread','bread','en'),
  ('Flour','орд','tg'),('Flour','мука','ru'),('Flour','flour','en'),
  ('Sugar','шакар','tg'),('Sugar','сахар','ru'),('Sugar','sugar','en'),
  ('Honey','асал','tg'),('Honey','мёд','ru'),('Honey','honey','en')
) as a(food_name, alias, language)
join public.shahrvand_food_catalog f
  on f.name_en ilike '%' || a.food_name || '%'
where f.is_active
on conflict (food_id, alias, language) do nothing;

create or replace function public.shahrvand_search_foods(p_query text, p_limit integer default 60)
returns setof public.shahrvand_food_catalog
language plpgsql
security definer
set search_path = ''
stable
as $$
declare
  v_query text := lower(trim(coalesce(p_query, '')));
begin
  if auth.uid() is null then
    raise exception 'AUTHENTICATION_REQUIRED' using errcode = '28000';
  end if;
  if length(v_query) < 2 then
    return query
      select f.* from public.shahrvand_food_catalog f
       where f.is_active
       order by f.name_tg
       limit least(greatest(coalesce(p_limit,60),1),80);
    return;
  end if;
  return query
    select f.*
      from public.shahrvand_food_catalog f
     where f.is_active
       and (
         lower(f.name_tg) like '%' || v_query || '%'
         or lower(f.name_ru) like '%' || v_query || '%'
         or lower(f.name_en) like '%' || v_query || '%'
         or exists (
           select 1 from public.shahrvand_food_aliases a
            where a.food_id = f.id and lower(a.alias) like '%' || v_query || '%'
         )
       )
     order by
       case when lower(f.name_tg) = v_query or lower(f.name_ru) = v_query or lower(f.name_en) = v_query then 0 else 1 end,
       f.name_tg
     limit least(greatest(coalesce(p_limit,60),1),80);
end;
$$;

revoke all on function public.shahrvand_search_foods(text, integer) from public, anon;
grant execute on function public.shahrvand_search_foods(text, integer) to authenticated;
