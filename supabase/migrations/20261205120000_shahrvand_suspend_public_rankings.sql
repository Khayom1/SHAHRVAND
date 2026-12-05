-- Privacy release gate: disable all existing leaderboard overloads, including legacy clients.
-- Apply only to the verified SHAHRVAND project; does not delete historical records.
do $$
declare f record;
begin
  for f in select n.nspname as schema_name, p.proname as function_name,
      pg_get_function_identity_arguments(p.oid) as args
    from pg_proc p join pg_namespace n on n.oid = p.pronamespace
    where (n.nspname = 'public' and p.proname = 'shahrvand_get_leaderboard')
       or (n.nspname = 'private' and p.proname = 'shahrvand_get_leaderboard_impl')
  loop
    execute format('revoke all on function %I.%I(%s) from public, anon, authenticated',
      f.schema_name, f.function_name, f.args);
  end loop;
end $$;
notify pgrst, 'reload schema';
