begin;
create table public.nightx_sync (
 owner_id uuid primary key default auth.uid() references auth.users(id) on delete cascade,
 revision integer not null check(revision>0),
 payload jsonb not null check(jsonb_typeof(payload)='object' and octet_length(payload::text)<=6292480)
);
alter table public.nightx_sync enable row level security;
revoke all on public.nightx_sync from anon,authenticated;
grant select,insert,update on public.nightx_sync to authenticated;
create policy sync_owner on public.nightx_sync for all to authenticated using(owner_id=(select auth.uid())) with check(owner_id=(select auth.uid()));
commit;
