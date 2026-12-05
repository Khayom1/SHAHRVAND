-- Revalidate authenticated Edge Function sessions after JWT verification.
create function public.shahrvand_has_live_session(p_user_id uuid,p_session_id uuid)
returns boolean language sql stable security definer set search_path='' as $$
 select exists(select 1 from public.shahrvand_profiles p join auth.sessions s on s.user_id=p.id
 where p.id=p_user_id and p.age>=18 and s.id=p_session_id
 and (s.not_after is null or s.not_after>now())
 and exists(select 1 from auth.refresh_tokens r where r.session_id=s.id and r.revoked=false))
$$;
revoke all on function public.shahrvand_has_live_session(uuid,uuid) from public,anon,authenticated;
grant execute on function public.shahrvand_has_live_session(uuid,uuid) to service_role;
