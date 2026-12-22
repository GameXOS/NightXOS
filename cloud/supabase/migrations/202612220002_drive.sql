begin;
create table public.nightx_folders (
 owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
 path text not null check (char_length(path) between 1 and 512 and path ~ '^[A-Za-z0-9_-]+(/[A-Za-z0-9_-]+)*$'),
 primary key(owner_id,path)
);
alter table public.nightx_folders enable row level security;
revoke all on public.nightx_folders from anon,authenticated;
grant select,insert,delete on public.nightx_folders to authenticated;
create policy folders_owner on public.nightx_folders for all to authenticated using(owner_id=(select auth.uid())) with check(owner_id=(select auth.uid()));
alter table public.nightx_items add column folder_path text;
alter table public.nightx_items add constraint nightx_item_folder foreign key(owner_id,folder_path) references public.nightx_folders(owner_id,path) on delete restrict;
commit;
