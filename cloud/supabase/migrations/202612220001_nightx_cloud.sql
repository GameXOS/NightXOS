-- NightX Cloud: private-by-default metadata and storage.
begin;
create table public.nightx_devices (
 id uuid primary key default gen_random_uuid(),
 owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
 label text not null check (char_length(label) between 1 and 100),
 created_at timestamptz not null default now()
);
create table public.nightx_items (
 id uuid primary key default gen_random_uuid(),
 owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
 kind text not null check (kind in ('drive','photo','backup')),
 object_path text not null,
 updated_at timestamptz not null default now(),
 unique(owner_id,object_path),
 check (split_part(object_path,'/',1)=owner_id::text)
);
alter table public.nightx_devices enable row level security;
alter table public.nightx_items enable row level security;
revoke all on public.nightx_devices, public.nightx_items from anon, authenticated;
grant select,insert,update,delete on public.nightx_devices, public.nightx_items to authenticated;
create policy nightx_devices_owner on public.nightx_devices for all to authenticated using (owner_id=(select auth.uid())) with check (owner_id=(select auth.uid()));
create policy nightx_items_owner on public.nightx_items for all to authenticated using (owner_id=(select auth.uid())) with check (owner_id=(select auth.uid()));
insert into storage.buckets(id,name,public,file_size_limit) values ('nightx-private','nightx-private',false,52428800);
create policy nightx_private_read on storage.objects for select to authenticated using (bucket_id='nightx-private' and (storage.foldername(name))[1]=(select auth.uid())::text);
create policy nightx_private_insert on storage.objects for insert to authenticated with check (bucket_id='nightx-private' and (storage.foldername(name))[1]=(select auth.uid())::text);
create policy nightx_private_delete on storage.objects for delete to authenticated using (bucket_id='nightx-private' and (storage.foldername(name))[1]=(select auth.uid())::text);
-- No object overwrite policy: use new versioned object paths.
commit;
