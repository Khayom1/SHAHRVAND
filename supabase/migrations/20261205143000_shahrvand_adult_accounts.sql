-- Restrict online registration while a verified minor consent flow is unavailable.
alter table public.shahrvand_profiles add constraint shahrvand_online_adults_only check (age >= 18);
