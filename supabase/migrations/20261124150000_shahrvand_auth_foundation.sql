-- Required foundation for SHAHRVAND on a clean Supabase project.
create schema if not exists private;
revoke all on schema private from public, anon;
grant usage on schema private to service_role;
create table public.shahrvand_profiles (
 id uuid primary key references auth.users(id) on delete cascade,
 first_name text not null check (char_length(btrim(first_name)) between 1 and 60),
 last_name text check (last_name is null or char_length(btrim(last_name)) between 1 and 60),
 age smallint not null check (age between 7 and 120),
 login text not null unique check (login ~ '^[a-z0-9][a-z0-9._-]{3,23}$'),
 created_at timestamptz not null default now()
);
alter table public.shahrvand_profiles enable row level security;
revoke all on public.shahrvand_profiles from public, anon, authenticated;
grant select on public.shahrvand_profiles to authenticated;
grant select, insert, update, delete on public.shahrvand_profiles to service_role;
create policy shahrvand_profile_read_own on public.shahrvand_profiles for select to authenticated using ((select auth.uid()) = id);
create table private.shahrvand_auth_rate_limits (
 ip_hash text not null check (ip_hash ~ '^[a-f0-9]{64}$'),
 action text not null check (action in ('register','login')),
 window_start timestamptz not null,
 attempts integer not null check (attempts > 0),
 primary key (ip_hash, action)
);
alter table private.shahrvand_auth_rate_limits enable row level security;
revoke all on private.shahrvand_auth_rate_limits from public, anon, authenticated;
grant select, insert, update, delete on private.shahrvand_auth_rate_limits to service_role;
create index shahrvand_auth_rate_limits_window_idx on private.shahrvand_auth_rate_limits(window_start);
create function public.shahrvand_check_auth_rate_limit(p_ip_hash text,p_action text,p_limit integer)
returns boolean language plpgsql security invoker set search_path='' as $$
declare v_now timestamptz:=clock_timestamp(); v_attempts integer;
begin
 if p_ip_hash is null or p_ip_hash !~ '^[a-f0-9]{64}$' or p_action is null or p_action not in ('register','login') or p_limit is null or p_limit not between 1 and 10 then return false; end if;
 delete from private.shahrvand_auth_rate_limits where window_start < v_now - interval '24 hours';
 insert into private.shahrvand_auth_rate_limits as r (ip_hash,action,window_start,attempts)
 values (p_ip_hash,p_action,v_now,1)
 on conflict (ip_hash,action) do update set
 window_start=case when r.window_start <= v_now-interval '15 minutes' then v_now else r.window_start end,
 attempts=case when r.window_start <= v_now-interval '15 minutes' then 1 else least(r.attempts+1,11) end
 returning attempts into v_attempts;
 return v_attempts <= least(p_limit,case when p_action='register' then 5 else 10 end);
end; $$;
revoke all on function public.shahrvand_check_auth_rate_limit(text,text,integer) from public,anon,authenticated;
grant execute on function public.shahrvand_check_auth_rate_limit(text,text,integer) to service_role;
