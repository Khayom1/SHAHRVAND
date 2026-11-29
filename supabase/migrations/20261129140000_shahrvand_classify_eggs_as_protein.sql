update public.shahrvand_food_catalog
set category='meat_fish_eggs',updated_at=now()
where category='dairy' and (name_en ilike '%egg%' or name_ru ilike '%яйц%' or name_tg ilike '%тухм%');