begin;
alter table public.nightx_devices add column platform text not null default 'Unknown' check(char_length(platform) between 1 and 40);
alter table public.nightx_devices add column last_sync_at timestamptz;
create function public.nightx_touch_device(device_id uuid) returns boolean language plpgsql security invoker set search_path='' as $$
begin
 update public.nightx_devices set last_sync_at=now() where id=device_id and owner_id=(select auth.uid());
 return found;
end; $$;
revoke all on function public.nightx_touch_device(uuid) from public,anon;
grant execute on function public.nightx_touch_device(uuid) to authenticated;
commit;
