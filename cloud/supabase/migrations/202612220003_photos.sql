begin;
create table public.nightx_albums (
 owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
 id uuid not null default gen_random_uuid(),
 name text not null check(char_length(trim(name)) between 1 and 100),
 primary key(owner_id,id)
);
alter table public.nightx_albums enable row level security;
revoke all on public.nightx_albums from anon,authenticated;
grant select,insert on public.nightx_albums to authenticated;
create policy albums_owner on public.nightx_albums for all to authenticated using(owner_id=(select auth.uid())) with check(owner_id=(select auth.uid()));
alter table public.nightx_items add column album_id uuid;
alter table public.nightx_items add constraint nightx_photo_album foreign key(owner_id,album_id) references public.nightx_albums(owner_id,id);
alter table public.nightx_items add check(album_id is null or kind='photo');
commit;
