-- Recovery credentials never enter a client-readable schema.
create table private.shahrvand_account_recovery (
 user_id uuid primary key references auth.users(id) on delete cascade,
 code_hash text not null unique check(code_hash ~ '^[0-9a-f]{64}$'),
 created_at timestamptz not null default now()
);
alter table private.shahrvand_account_recovery enable row level security;
revoke all on private.shahrvand_account_recovery from public,anon,authenticated;
grant select,insert,update,delete on private.shahrvand_account_recovery to service_role;
grant usage on schema private to service_role;
create function public.shahrvand_set_recovery_code(p_user_id uuid,p_hash text) returns void
language sql security invoker set search_path='' as $$
 insert into private.shahrvand_account_recovery(user_id,code_hash) values(p_user_id,p_hash)
 on conflict(user_id) do update set code_hash=excluded.code_hash,created_at=now()
$$;
create function public.shahrvand_consume_recovery_code(p_user_id uuid,p_hash text) returns boolean
language plpgsql security invoker set search_path='' as $$
declare n int;
begin
 delete from private.shahrvand_account_recovery where user_id=p_user_id and code_hash=p_hash;
 get diagnostics n=row_count;
 return n=1;
end $$;
revoke all on function public.shahrvand_set_recovery_code(uuid,text),public.shahrvand_consume_recovery_code(uuid,text) from public,anon,authenticated;
grant execute on function public.shahrvand_set_recovery_code(uuid,text),public.shahrvand_consume_recovery_code(uuid,text) to service_role;
