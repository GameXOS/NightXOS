begin;
create policy nightx_devices_mfa on public.nightx_devices as restrictive for all to authenticated using ((select auth.jwt()->>'aal')='aal2') with check ((select auth.jwt()->>'aal')='aal2');
create policy nightx_items_mfa on public.nightx_items as restrictive for all to authenticated using ((select auth.jwt()->>'aal')='aal2') with check ((select auth.jwt()->>'aal')='aal2');
create policy nightx_folders_mfa on public.nightx_folders as restrictive for all to authenticated using ((select auth.jwt()->>'aal')='aal2') with check ((select auth.jwt()->>'aal')='aal2');
create policy nightx_albums_mfa on public.nightx_albums as restrictive for all to authenticated using ((select auth.jwt()->>'aal')='aal2') with check ((select auth.jwt()->>'aal')='aal2');
create policy nightx_sync_mfa on public.nightx_sync as restrictive for all to authenticated using ((select auth.jwt()->>'aal')='aal2') with check ((select auth.jwt()->>'aal')='aal2');
create policy nightx_storage_mfa on storage.objects as restrictive for all to authenticated using (bucket_id <> 'nightx-private' or (select auth.jwt()->>'aal')='aal2') with check (bucket_id <> 'nightx-private' or (select auth.jwt()->>'aal')='aal2');
commit;
