-- Reject signed-but-revoked JWTs and identities without an adult profile.
create function private.shahrvand_live_account() returns boolean
language sql stable security definer set search_path='' as $$
 select exists (
 select 1 from public.shahrvand_profiles p join auth.sessions s on s.user_id=p.id
 where p.id=auth.uid() and p.age>=18
 and s.id=case when (auth.jwt()->>'session_id') ~ '^[0-9a-fA-F-]{36}$' then (auth.jwt()->>'session_id')::uuid else null end
 and (s.not_after is null or s.not_after>now())
 and exists (select 1 from auth.refresh_tokens r where r.session_id=s.id and r.revoked=false)
 )
$$;
revoke all on function private.shahrvand_live_account() from public,anon;
grant execute on function private.shahrvand_live_account() to authenticated;
create policy shahrvand_live_session_required on public.shahrvand_profiles as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create policy shahrvand_live_session_required on public.shahrvand_notes as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create policy shahrvand_live_session_required on public.shahrvand_financial_entries as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create policy shahrvand_live_session_required on public.shahrvand_weekly_completions as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create policy shahrvand_live_session_required on public.shahrvand_activity_sessions as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create policy shahrvand_live_session_required on public.shahrvand_user_interests as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create policy shahrvand_live_session_required on public.shahrvand_achievement_awards as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create policy shahrvand_live_session_required on public.shahrvand_sleep_completions as restrictive for all to authenticated using ((select private.shahrvand_live_account())) with check ((select private.shahrvand_live_account()));
create or replace function private.shahrvand_get_daily_quiz_impl() returns jsonb language plpgsql security definer set search_path='' as $$
declare u uuid:=auth.uid(); d date:=(now() at time zone 'Asia/Dushanbe')::date; b private.shahrvand_daily_quiz_bank%rowtype; a private.shahrvand_daily_quiz_attempts%rowtype;
begin
 if not private.shahrvand_live_account() then raise exception 'AUTH_REQUIRED' using errcode='28000'; end if;
 select * into a from private.shahrvand_daily_quiz_attempts where user_id=u and quiz_date=d;
 select * into b from private.shahrvand_daily_quiz_bank where task_id=coalesce(a.task_id,private.shahrvand_quiz_for_day(d));
 return jsonb_build_object('date',d,'id',b.task_id,'question',b.question,'options',b.options,'answered',a.user_id is not null,'correct',a.correct,'selected',a.selected_option,'explanation',case when a.user_id is not null then b.explanation else null end,'xp',case when a.correct then 10 else 0 end);
end $$;
create or replace function private.shahrvand_submit_daily_quiz_impl(p_task_id text,p_option integer) returns jsonb language plpgsql security definer set search_path='' as $$
declare u uuid:=auth.uid(); d date:=(now() at time zone 'Asia/Dushanbe')::date; b private.shahrvand_daily_quiz_bank%rowtype; ok boolean; inserted integer;
begin
 if not private.shahrvand_live_account() then raise exception 'AUTH_REQUIRED' using errcode='28000'; end if;
 if p_option is null or p_option not between 0 and 2 or p_task_id is distinct from private.shahrvand_quiz_for_day(d) then raise exception 'QUIZ_NOT_AVAILABLE' using errcode='22023'; end if;
 select * into b from private.shahrvand_daily_quiz_bank where task_id=p_task_id;
 ok:=p_option=b.correct_option;
 insert into private.shahrvand_daily_quiz_attempts(user_id,quiz_date,task_id,selected_option,correct) values(u,d,p_task_id,p_option,ok) on conflict(user_id,quiz_date) do nothing;
 get diagnostics inserted=row_count;
 if inserted=1 and ok then
 insert into public.shahrvand_weekly_completions(user_id,task_id,completed_on,week_start,xp_awarded) values(u,p_task_id,d,date_trunc('week',d::timestamp)::date,10) on conflict(user_id,task_id,completed_on) do nothing;
 end if;
 return private.shahrvand_get_daily_quiz_impl();
end $$;
create or replace function private.shahrvand_get_my_achievements_impl()
returns jsonb language plpgsql security definer set search_path = ''
as $$
declare
  v_user_id uuid := auth.uid();
  v_count integer;
  v_total_xp integer;
  v_from integer;
  v_next integer;
  v_rows jsonb;
begin
  if not private.shahrvand_live_account() then raise exception 'AUTH_REQUIRED' using errcode = '28000'; end if;
  insert into public.shahrvand_achievement_awards(user_id, achievement_code, achievement_kind)
    values (v_user_id, 'app_entry', 'badge') on conflict (user_id, achievement_code) do nothing;
  perform private.shahrvand_sync_achievement_awards(v_user_id);
  select
    (select count(*) from public.shahrvand_weekly_completions w where w.user_id = v_user_id)
    + (select count(*) from public.shahrvand_activity_sessions a
       where a.user_id = v_user_id and a.status = 'verified' and a.xp_awarded > 0)
  into v_count;
  select coalesce(sum(s.xp),0)::integer into v_total_xp
  from (
    select w.xp_awarded::integer xp from public.shahrvand_weekly_completions w where w.user_id = v_user_id
    union all
    select a.xp_awarded::integer from public.shahrvand_activity_sessions a
      where a.user_id = v_user_id and a.status = 'verified' and a.xp_awarded > 0
    union all
    select sl.xp_awarded::integer from public.shahrvand_sleep_completions sl where sl.user_id = v_user_id
  ) s;
  v_from := case when v_count < 10 then 0 when v_count < 25 then 10 when v_count < 50 then 25 when v_count < 100 then 50 else 100 end;
  v_next := case when v_count < 10 then 10 when v_count < 25 then 25 when v_count < 50 then 50 when v_count < 100 then 100 else 100 end;
  select coalesce(jsonb_agg(jsonb_build_object('code',achievement_code,'kind',achievement_kind,'awarded_at',awarded_at)
    order by awarded_at,achievement_code),'[]'::jsonb)
    into v_rows from public.shahrvand_achievement_awards where user_id = v_user_id;
  return jsonb_build_object(
    'ok',true,'total_xp',v_total_xp,'verified_tasks',v_count,'progress_from',v_from,
    'next_threshold',v_next,
    'progress',case when v_next=v_from then 1 else least(1,greatest(0,(v_count-v_from)::numeric/(v_next-v_from))) end,
    'achievements',v_rows
  );
end;
$$;
revoke all on function private.shahrvand_get_my_achievements_impl() from public,anon;
grant execute on function private.shahrvand_get_my_achievements_impl() to authenticated;

revoke execute on function public.shahrvand_set_my_interests(text[]),private.shahrvand_set_my_interests_impl(text[]) from public,anon,authenticated;
