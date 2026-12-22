import {folderPath,visibleFolders,visibleItems,ownedPath} from './drive.mjs';
let currentFolder='';
import {account} from './account.mjs';
import {createClient} from 'https://cdn.jsdelivr.net/npm/@supabase/supabase-js@2.49.4/+esm';
const $=id=>document.getElementById(id);
let client;
const check=r=>{if(r.error)throw r.error;return r.data};
const bind=(id,fn)=>$(id).addEventListener('click',async()=>{try{await fn();$('status').textContent='Completed';}catch(e){$('status').textContent=e.message||'Request failed';}});
const accounts=()=>account(api().auth);
const api=()=>{if(!client)throw Error('Connect first');return client};
async function user(){const d=check(await api().auth.getUser());if(!d.user)throw Error('Sign in first');return d.user}
bind('connect',()=>{if(client)throw Error('Reload to change projects');const url=new URL($('url').value);if(url.protocol!=='https:'||!url.hostname.endsWith('.supabase.co'))throw Error('Use an HTTPS Supabase project URL');const key=$('key').value.trim();if(!key.startsWith('sb_publishable_'))throw Error('Use a publishable key, never a secret key');client=createClient(url.origin,key,{auth:{persistSession:false,autoRefreshToken:true}});});
bind('signup',async()=>{await accounts().register($('email').value,$('password').value);$('password').value='';$('accountState').textContent='Check email for confirmation code';});
bind('login',async()=>{await accounts().login($('email').value,$('password').value);$('password').value='';$('accountState').textContent='Signed in';});
bind('confirmEmail',async()=>{await accounts().confirm($('email').value,$('emailCode').value);$('emailCode').value='';$('accountState').textContent='Email confirmed';});
bind('resetPassword',async()=>{await accounts().reset($('email').value);$('accountState').textContent='Check email for recovery code';});
bind('recoverPassword',async()=>{await accounts().recover($('email').value,$('emailCode').value,$('password').value);$('emailCode').value='';$('password').value='';$('accountState').textContent='Password updated';});
bind('logout',async()=>{await accounts().logout();currentFolder='';$('folderLocation').textContent='/';$('folders').replaceChildren();$('accountState').textContent='Signed out';$('password').value='';$('emailCode').value='';for(const id of ['items','devices','factorInfo'])$(id).replaceChildren();for(const id of ['factor','otp','settings','file'])$(id).value='';});
bind('enroll',async()=>{await user();const d=check(await api().auth.mfa.enroll({factorType:'totp',friendlyName:'NightX Cloud'}));$('factor').value=d.id;$('factorInfo').textContent='Enter this secret in your authenticator, then verify: '+d.totp.secret;});
bind('factors',async()=>{const d=check(await api().auth.mfa.listFactors());$('factorInfo').textContent=d.all.map(f=>f.id+' '+f.status).join('\n');});
bind('verify',async()=>{check(await api().auth.mfa.challengeAndVerify({factorId:$('factor').value,code:$('otp').value}));$('otp').value='';$('factorInfo').textContent='Authenticator verified';});
async function put(file,kind){const u=await user();if(!file||file.size>52428800)throw Error('Select a file up to 50 MiB');if(kind==='photo'&&!file.type.startsWith('image/'))throw Error('Select an image');if(kind==='backup')JSON.parse(await file.text());const folder=kind==='drive'?currentFolder:null;const path=u.id+'/'+crypto.randomUUID()+'/'+(file.name.replace(/[^a-zA-Z0-9._-]/g,'_')||'file');const storage=api().storage.from('nightx-private');check(await storage.upload(path,file,{upsert:false}));try{check(await api().from('nightx_items').insert({kind,object_path:path,folder_path:folder||null}));}catch(e){await storage.remove([path]);throw e}await refresh();}
bind('upload',()=>put($('file').files[0],$('kind').value));
bind('backup',()=>{const data=JSON.parse($('settings').value);return put(new File([JSON.stringify(data)],'launcher-settings.json',{type:'application/json'}),'backup')});
function action(label,fn){const b=document.createElement('button');b.textContent=label;b.onclick=async()=>{try{await fn();$('status').textContent='Completed'}catch(e){$('status').textContent=e.message}};return b}
async function refresh(){const u=await user();const folders=check(await api().from('nightx_folders').select('path'));$('folderLocation').textContent='/'+currentFolder;$('folders').replaceChildren();for(const f of visibleFolders(folders,currentFolder)){const li=document.createElement('li');li.append(action(f.path.split('/').pop(),async()=>{currentFolder=f.path;await refresh()}));$('folders').append(li)}const items=check(await api().from('nightx_items').select('id,kind,object_path,folder_path').order('updated_at',{ascending:false}));$('items').replaceChildren();for(const item of visibleItems(items,currentFolder)){const li=document.createElement('li');li.textContent=item.kind+' • '+item.object_path.split('/').pop();li.append(action('Download',async()=>{if(!ownedPath(u.id,item.object_path)|| (await user()).id!==u.id)throw Error('Access denied');const blob=check(await api().storage.from('nightx-private').download(item.object_path));const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download=item.object_path.split('/').pop();a.click();setTimeout(()=>URL.revokeObjectURL(url),1000)}));$('items').append(li)}
const devices=check(await api().from('nightx_devices').select('id,label'));$('devices').replaceChildren();for(const d of devices){const li=document.createElement('li');li.textContent=d.label;li.append(action('Remove record',async()=>{check(await api().from('nightx_devices').delete().eq('id',d.id));await refresh()}));$('devices').append(li)}}
bind('sync',refresh);
bind('register',async()=>{await user();check(await api().from('nightx_devices').insert({label:$('label').value.trim()}));await refresh()});

bind('createFolder',async()=>{await user();const path=folderPath(currentFolder,$('folderName').value);check(await api().from('nightx_folders').insert({path}));$('folderName').value='';await refresh()});
bind('upFolder',async()=>{currentFolder=currentFolder.split('/').slice(0,-1).join('/');await refresh()});
bind('refreshDrive',refresh);
