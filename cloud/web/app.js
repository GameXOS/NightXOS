import {confirmSession} from './confirmation.mjs';
import {cloudConfig,validateConfig} from './config.mjs';
import {encryptBackup,decryptBackup,requireAal2} from './security.mjs';
import {deviceLabel,devicePlatform,touchDevice} from './devices.mjs';
let selectedDevice=null;
import {publishSync,canAutoSync} from './sync.mjs';
let snapshot=null,syncBusy=false;
import {createBackup,restoreBackup} from './backup.mjs';
import {albumName,validatePhoto,albumPhotos} from './photos.mjs';
let previewUrl=null;
import {folderPath,visibleFolders,visibleItems,ownedPath} from './drive.mjs';
let currentFolder='';
import {account} from './account.mjs?v=otp8';
import {createClient} from 'https://cdn.jsdelivr.net/npm/@supabase/supabase-js@2.49.4/+esm';
const $=id=>document.getElementById(id);
let client;
const check=r=>{if(r.error)throw r.error;return r.data};
const bind=(id,fn)=>$(id).addEventListener('click',async()=>{try{await fn();$('status').textContent='Completed';}catch(e){$('status').textContent=e.message||'Request failed';if(['signup','login','resetPassword','recoverPassword'].includes(id))$('accountState').textContent=e.message||'Request failed';}});
const accounts=()=>account(api().auth);
const api=()=>{if(!client)throw Error('Connect first');return client};
async function signedIn(){const d=check(await api().auth.getUser());if(!d.user)throw Error('Sign in first');return d.user}
async function openConsole(){const u=await user();$('consoleIdentity').textContent=u.email||'NightX Account';$('personalConsole').hidden=false;window.dispatchEvent(new Event('nightx-cloud-ready'));}
async function user(){const u=await signedIn();requireAal2(check(await api().auth.mfa.getAuthenticatorAssuranceLevel()).currentLevel);return u}
function connectProject(url,key){if(client)throw Error('Reload to change projects');const c=validateConfig(url,key);client=createClient(c.url,c.key,{auth:{persistSession:false,autoRefreshToken:true}});const n=$('connectionNotice');n.textContent='Cloud project configured';n.dataset.tr='Bulut projesi yapılandırıldı';n.dataset.connected='true';window.dispatchEvent(new Event('nightx-connected'));}
bind('connect',()=>connectProject($('url').value.trim(),$('key').value.trim()));
if(cloudConfig.url&&cloudConfig.publishableKey){try{connectProject(cloudConfig.url,cloudConfig.publishableKey)}catch(e){$('status').textContent=e.message}}
function passwordVisibility(show){$('password').type=show?'text':'password';$('togglePassword').setAttribute('aria-pressed',String(show));$('togglePassword').setAttribute('aria-label',show?'Hide password':'Show password');$('eyeSlash').toggleAttribute('hidden',!show);}
$('togglePassword').onclick=()=>passwordVisibility($('password').type==='password');
let activeAuthMode='login';
function authMode(mode){passwordVisibility(false);activeAuthMode=mode;$('switchHint').textContent=mode==='login'?'Don’t have an account?':'Already have an account?';$('switchAuth').textContent=mode==='login'?'Create an account':'Back to Log In';const login=mode==='login',signup=mode==='signup',confirm=mode==='confirm',recover=mode==='recover';for(const [id,visible] of Object.entries({password:login||signup||recover,login,signup,emailCode:confirm||recover,confirmEmail:confirm,confirmationStatus:confirm,resetPassword:login,recoverPassword:recover,recoveryHint:recover}))$(id).hidden=!visible;$('togglePassword').parentElement.hidden=$('password').hidden;$('loginTab').setAttribute('aria-pressed',String(login));$('signupTab').setAttribute('aria-pressed',String(signup||confirm));$('authTitle').textContent=({login:'Log in',signup:'Create an account',confirm:'Verify your email',recover:'Reset your password'})[mode];$('password').autocomplete=signup||recover?'new-password':'current-password';}
$('switchAuth').onclick=()=>authMode(activeAuthMode==='login'?'signup':'login');
$('loginTab').onclick=()=>authMode('login');$('signupTab').onclick=()=>authMode('signup');authMode('login');
bind('signup',async()=>{await accounts().register($('email').value,$('password').value);$('password').value='';passwordVisibility(false);$('accountState').textContent='Check email for confirmation code';authMode('confirm');});
bind('login',async()=>{await accounts().login($('email').value,$('password').value);$('password').value='';passwordVisibility(false);$('accountState').textContent='Signed in. Verify your authenticator to access Cloud.';const a=check(await api().auth.mfa.getAuthenticatorAssuranceLevel());if(a.currentLevel==='aal2')await openConsole();else await prepareMfa();});
const confirmButton=$('confirmEmail');
confirmButton.disabled=false;
$('confirmationStatus').dataset.state='ready';
$('confirmationStatus').textContent=document.documentElement.lang==='tr'?'Doğrulama hazır.':'Ready to verify.';
confirmButton.addEventListener('click',async()=>{
 const tr=document.documentElement.lang==='tr',notice=$('confirmationStatus');
 const msg=(en,t)=>tr?t:en;
 confirmButton.disabled=true;confirmButton.setAttribute('aria-busy','true');
 notice.dataset.state='busy';notice.textContent=msg('Verifying email…','E-posta doğrulanıyor…');
 const timer=setTimeout(()=>{notice.textContent=msg('Still waiting for server…','Sunucu yanıtı bekleniyor…')},10000);
 try{
 const route=await confirmSession(accounts(),api().auth,$('email').value,$('emailCode').value);
 $('emailCode').value='';notice.dataset.state='success';
 const message=route==='login'?msg('Email verified. Sign in with your password.','E-posta doğrulandı. Parolanızla giriş yapın.'):route==='mfa'?msg('Email verified. Complete authenticator verification.','E-posta doğrulandı. İki aşamalı doğrulamayı tamamlayın.'):msg('Email verified. Cloud access ready.','E-posta doğrulandı. Bulut erişimi hazır.');
 if(route==='login')authMode('login');notice.textContent=message;$('accountState').textContent=message;$('status').textContent=message;
 if(route==='ready')await openConsole();else if(route==='mfa'){ await prepareMfa(); }
 }catch(e){notice.dataset.state='error';notice.textContent=msg('Verification failed: ','Doğrulama başarısız: ')+(e.message||msg('Unknown error','Bilinmeyen hata'));$('status').textContent=notice.textContent;}
 finally{clearTimeout(timer);confirmButton.disabled=false;confirmButton.removeAttribute('aria-busy');}
});
bind('resetPassword',async()=>{await accounts().reset($('email').value);$('accountState').textContent='Check email for recovery code';authMode('recover');});
bind('recoverPassword',async()=>{await accounts().recover($('email').value,$('emailCode').value,$('password').value);$('emailCode').value='';$('password').value='';passwordVisibility(false);$('accountState').textContent='Password updated';authMode('login');});
bind('logout',async()=>{await accounts().logout();$('personalConsole').hidden=true;$('consoleIdentity').textContent='';window.dispatchEvent(new Event('nightx-connected'));$('backupPassphrase').value='';$('encryptedFile').value='';selectedDevice=null;$('activeDevice').textContent='No device selected';snapshot=null;$('autoSync').checked=false;$('syncRevision').textContent='Fetch cloud revision first.';$('backups').replaceChildren();clearPreview();$('gallery').replaceChildren();$('albumSelect').replaceChildren(new Option('All photos / no album',''));$('photoFiles').value='';$('photoConsent').checked=false;currentFolder='';$('folderLocation').textContent='/';$('folders').replaceChildren();$('accountState').textContent='Signed out';authMode('login');$('password').value='';passwordVisibility(false);$('emailCode').value='';for(const id of ['items','devices','factorInfo'])$(id).replaceChildren();for(const id of ['factor','otp','settings','file'])$(id).value='';});
$('consoleLogout').onclick=()=>$('logout').click();
async function prepareMfa(){
 await signedIn();
 window.dispatchEvent(new Event('nightx-mfa-required'));
 const d=check(await api().auth.mfa.listFactors());
 const verified=d.totp.find(f=>f.status==='verified');
 $('factorInfo').replaceChildren();$('otp').value='';
 if(verified){$('factor').value=verified.id;$('securityNotice').textContent='Enter the code from your existing authenticator.';$('enroll').disabled=true;return;}
 $('factor').value='';$('enroll').disabled=false;
 $('securityNotice').textContent='First-time setup: select Set up authenticator, scan the QR code, then enter the six-digit code.';
}
bind('enroll',async()=>{
 await signedIn();
 const factors=check(await api().auth.mfa.listFactors());
 if(factors.totp.some(f=>f.status==='verified')){await prepareMfa();return;}
 for(const f of factors.all.filter(f=>f.factor_type==='totp'&&f.status==='unverified'))check(await api().auth.mfa.unenroll({factorId:f.id}));
 const d=check(await api().auth.mfa.enroll({factorType:'totp',friendlyName:'NightX Cloud'}));
 $('factor').value=d.id;
 const panel=$('factorInfo');panel.replaceChildren();
 const qr=d.totp.qr_code;
 if(typeof qr==='string'&&qr.startsWith('data:image/svg+xml;')){const img=document.createElement('img');img.src=qr;img.alt='Scan with your authenticator';img.width=200;img.height=200;panel.append(img);}
 panel.append(document.createTextNode('\nManual setup key: '+d.totp.secret+'\nEnter the six-digit code from your authenticator.'));
});
bind('factors',prepareMfa);
bind('verify',async()=>{if(!/^[0-9]{6}$/.test($('otp').value)||!$('factor').value)throw Error('Set up your authenticator first and enter six digits.');check(await api().auth.mfa.challengeAndVerify({factorId:$('factor').value,code:$('otp').value}));$('otp').value='';$('factorInfo').textContent='Authenticator verified';await openConsole();});
async function put(file,kind,album=null,refreshAfter=true){const u=await user();if(!file||file.size>52428800)throw Error('Select a file up to 50 MiB');if(kind==='photo')validatePhoto(file);if(kind==='backup')await restoreBackup(await file.text());const folder=kind==='drive'?currentFolder:null;const path=u.id+'/'+crypto.randomUUID()+'/'+(file.name.replace(/[^a-zA-Z0-9._-]/g,'_')||'file');const storage=api().storage.from('nightx-private');check(await storage.upload(path,file,{upsert:false}));try{check(await api().from('nightx_items').insert({kind,object_path:path,folder_path:folder||null,album_id:album}));}catch(e){await storage.remove([path]);throw e}if(refreshAfter)await refresh();}
bind('upload',()=>put($('file').files[0],$('kind').value));
bind('backup',async()=>{const b=await createBackup(JSON.parse($('settings').value));await put(new File([JSON.stringify(b)],'launcher-settings.json',{type:'application/json'}),'backup',null,false);await refreshBackups()});
function action(label,fn){const b=document.createElement('button');b.textContent=label;b.onclick=async()=>{try{await fn();$('status').textContent='Completed'}catch(e){$('status').textContent=e.message}};return b}
async function refresh(){const u=await user();const folders=check(await api().from('nightx_folders').select('path'));$('folderLocation').textContent='/'+currentFolder;$('folders').replaceChildren();for(const f of visibleFolders(folders,currentFolder)){const li=document.createElement('li');li.append(action(f.path.split('/').pop(),async()=>{currentFolder=f.path;await refresh()}));$('folders').append(li)}const items=check(await api().from('nightx_items').select('id,kind,object_path,folder_path').order('updated_at',{ascending:false}));$('items').replaceChildren();for(const item of visibleItems(items.filter(x=>x.kind==='drive'),currentFolder)){const li=document.createElement('li');li.textContent=item.kind+' • '+item.object_path.split('/').pop();li.append(action('Download',async()=>{if(!ownedPath(u.id,item.object_path)|| (await user()).id!==u.id)throw Error('Access denied');const blob=check(await api().storage.from('nightx-private').download(item.object_path));const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download=item.object_path.split('/').pop();a.click();setTimeout(()=>URL.revokeObjectURL(url),1000)}));$('items').append(li)}
await refreshDevices()}
bind('sync',refresh);
bind('register',async()=>{const u=await user();const d=check(await api().from('nightx_devices').insert({label:deviceLabel($('label').value),platform:devicePlatform(navigator.userAgent)}).select('id,label').single());if((await user()).id!==u.id)throw Error('Session changed');selectedDevice={uid:u.id,id:d.id};$('activeDevice').textContent=d.label;$('label').value='';await refreshDevices()});

bind('createFolder',async()=>{await user();const path=folderPath(currentFolder,$('folderName').value);check(await api().from('nightx_folders').insert({path}));$('folderName').value='';await refresh()});
bind('upFolder',async()=>{currentFolder=currentFolder.split('/').slice(0,-1).join('/');await refresh()});
bind('refreshDrive',refresh);

function clearPreview(){if(previewUrl)URL.revokeObjectURL(previewUrl);previewUrl=null;$('photoPreview').removeAttribute('src');$('photoPreview').hidden=true}
async function refreshPhotos(){const u=await user();clearPreview();const selected=$('albumSelect').value;const albums=check(await api().from('nightx_albums').select('id,name').order('name'));$('albumSelect').replaceChildren(new Option('All photos / no album',''));for(const a of albums)$('albumSelect').append(new Option(a.name,a.id));$('albumSelect').value=albums.some(a=>a.id===selected)?selected:'';const rows=check(await api().from('nightx_items').select('kind,album_id,object_path').eq('kind','photo').order('updated_at',{ascending:false}));$('gallery').replaceChildren();for(const row of albumPhotos(rows,$('albumSelect').value)){const li=document.createElement('li');li.textContent=row.object_path.split('/').pop();const load=async()=>{if(!ownedPath(u.id,row.object_path)||(await user()).id!==u.id)throw Error('Access denied');const blob=check(await api().storage.from('nightx-private').download(row.object_path));validatePhoto(blob);if((await user()).id!==u.id)throw Error('Session changed');return blob};li.append(action('Preview',async()=>{const blob=await load();clearPreview();previewUrl=URL.createObjectURL(blob);$('photoPreview').src=previewUrl;$('photoPreview').hidden=false}),action('Download',async()=>{const blob=await load();const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download=row.object_path.split('/').pop();a.click();setTimeout(()=>URL.revokeObjectURL(url),1000)}));$('gallery').append(li)}}
bind('createAlbum',async()=>{await user();check(await api().from('nightx_albums').insert({name:albumName($('albumName').value)}));$('albumName').value='';await refreshPhotos()});
bind('uploadPhotos',async()=>{if(!$('photoConsent').checked)throw Error('Confirm selected photo backup');const files=[...$('photoFiles').files];if(!files.length||files.length>20)throw Error('Select 1–20 photos');files.forEach(validatePhoto);const album=$('albumSelect').value||null;$('photoConsent').checked=false;for(const file of files)await put(file,'photo',album,false);$('photoFiles').value='';await refreshPhotos()});
bind('refreshPhotos',refreshPhotos);
bind('closePreview',clearPreview);
$('albumSelect').addEventListener('change',()=>refreshPhotos().catch(e=>$('status').textContent=e.message));

async function refreshBackups(){const u=await user();const rows=check(await api().from('nightx_items').select('object_path,updated_at').eq('kind','backup').order('updated_at',{ascending:false}));if((await user()).id!==u.id)throw Error('Session changed');$('backups').replaceChildren();for(const row of rows){const li=document.createElement('li');li.textContent=new Date(row.updated_at).toLocaleString();li.append(action('Verify and restore',async()=>{if(!ownedPath(u.id,row.object_path)||(await user()).id!==u.id)throw Error('Access denied');const blob=check(await api().storage.from('nightx-private').download(row.object_path));if(blob.size>6292480)throw Error('Backup too large');const settings=await restoreBackup(await blob.text());if((await user()).id!==u.id)throw Error('Session changed');$('settings').value=JSON.stringify(settings,null,2)}));$('backups').append(li)}}
bind('backupHistory',refreshBackups);
bind('exportRestored',async()=>{await user();const b=await createBackup(JSON.parse($('settings').value));const settings=await restoreBackup(JSON.stringify(b));const url=URL.createObjectURL(new Blob([JSON.stringify(settings,null,2)],{type:'application/json'}));const a=document.createElement('a');a.href=url;a.download='nightx-launcher-settings.json';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000)});

async function syncTask(fn){if(syncBusy)throw Error('Sync already running');syncBusy=true;try{return await fn()}finally{syncBusy=false}}
async function fetchSnapshot(){return syncTask(async()=>{const u=await user();const row=check(await api().from('nightx_sync').select('revision,payload').eq('owner_id',u.id).maybeSingle());if((await user()).id!==u.id)throw Error('Session changed');snapshot={uid:u.id,revision:row?.revision||0,payload:row?.payload||null};await markDevice(u.id);$('syncRevision').textContent='Cloud revision '+snapshot.revision+' — editor unchanged';})}
bind('fetchSync',fetchSnapshot);
bind('publishSync',()=>syncTask(async()=>{const u=await user();if(!snapshot||snapshot.uid!==u.id)throw Error('Fetch cloud revision first');const payload=await createBackup(JSON.parse($('settings').value));const revision=await publishSync(api(),u.id,snapshot.revision,payload);snapshot={uid:u.id,revision,payload};await markDevice(u.id);$('syncRevision').textContent='Published revision '+revision;}));
bind('applySync',()=>syncTask(async()=>{const u=await user();if(!snapshot?.payload||snapshot.uid!==u.id)throw Error('Fetch cloud settings first');const settings=await restoreBackup(JSON.stringify(snapshot.payload));if((await user()).id!==u.id)throw Error('Session changed');if(confirm('Replace current editor settings with cloud revision '+snapshot.revision+'?'))$('settings').value=JSON.stringify(settings,null,2);}));
setInterval(()=>{if(canAutoSync($('autoSync').checked,!document.hidden,syncBusy))fetchSnapshot().catch(e=>{$('status').textContent=e.message;$('autoSync').checked=false})},30000);

async function markDevice(uid){if(selectedDevice?.uid!==uid)return;try{if(!await touchDevice(api(),selectedDevice.id)){selectedDevice=null;$('activeDevice').textContent='Device record removed'}}catch(e){$('activeDevice').textContent='Sync timestamp update failed'}}
async function refreshDevices(){const u=await user();const rows=check(await api().from('nightx_devices').select('id,label,platform,created_at,last_sync_at').order('created_at',{ascending:false}));if((await user()).id!==u.id)throw Error('Session changed');$('devices').replaceChildren();for(const d of rows){const li=document.createElement('li');li.textContent=d.label+' • '+d.platform+' • Registered '+new Date(d.created_at).toLocaleString()+' • Last sync '+(d.last_sync_at?new Date(d.last_sync_at).toLocaleString():'Never');li.append(action('Select this device',async()=>{if((await user()).id!==u.id)throw Error('Session changed');selectedDevice={uid:u.id,id:d.id};$('activeDevice').textContent=d.label}),action('Remove record',async()=>{if((await user()).id!==u.id)throw Error('Session changed');if(!confirm('Remove this device record? This does not revoke login sessions.'))return;check(await api().from('nightx_devices').delete().eq('id',d.id).eq('owner_id',u.id));if(selectedDevice?.id===d.id){selectedDevice=null;$('activeDevice').textContent='No device selected'}await refreshDevices()}));$('devices').append(li)}}
bind('refreshDevices',refreshDevices);

bind('checkSecurity',async()=>{await signedIn();const d=check(await api().auth.mfa.getAuthenticatorAssuranceLevel());$('factorInfo').textContent='Session assurance: '+d.currentLevel;});
bind('encryptExport',async()=>{await user();const password=$('backupPassphrase').value;$('backupPassphrase').value='';const b=await createBackup(JSON.parse($('settings').value));const encrypted=await encryptBackup(JSON.stringify(b),password);const url=URL.createObjectURL(new Blob([encrypted],{type:'application/json'}));const a=document.createElement('a');a.href=url;a.download='nightx-encrypted-backup.json';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000)});
bind('decryptImport',async()=>{const u=await user();const file=$('encryptedFile').files[0];const password=$('backupPassphrase').value;$('backupPassphrase').value='';if(!file||file.size>12586000)throw Error('Select an encrypted backup');const settings=await restoreBackup(await decryptBackup(await file.text(),password));if((await user()).id!==u.id)throw Error('Session changed');$('settings').value=JSON.stringify(settings,null,2);$('encryptedFile').value=''});
