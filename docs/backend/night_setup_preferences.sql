create table public.night_setup_preferences (
 user_id uuid primary key references auth.users(id) on delete cascade,
 theme text not null check (theme in ('liquid_glass','sapphire')),
 language text not null check (language in ('en','tr'))
);
alter table public.night_setup_preferences enable row level security;
revoke all on public.night_setup_preferences from public, anon, authenticated;
grant select, insert, update, delete on public.night_setup_preferences to authenticated;
create policy setup_select on public.night_setup_preferences for select to authenticated using ((select auth.uid())=user_id);
create policy setup_insert on public.night_setup_preferences for insert to authenticated with check ((select auth.uid())=user_id);
create policy setup_update on public.night_setup_preferences for update to authenticated using ((select auth.uid())=user_id) with check ((select auth.uid())=user_id);
create policy setup_delete on public.night_setup_preferences for delete to authenticated using ((select auth.uid())=user_id);