const sections=[...document.querySelectorAll('section')];let current=0,lang='en',unlocked=false;
const names=['Connect','Account','Drive','Photos','Backup','Sync','Web','Devices','Security'],tr=['Bağlantı','Hesap','Dosyalar','Fotoğraflar','Yedekleme','Eşitleme','Web','Cihazlar','Güvenlik'];
const paths=['M12 3v6m-4-3h8M5 12h14v8H5z','M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8M4 21v-2a8 8 0 0 1 16 0v2','M3 6h7l2 3h9v11H3z','M3 4h18v16H3z M3 17l6-6 4 4 3-3 5 5','M4 7h16v14H4z M3 3h18v4H3z M9 12h6','M4 10a8 8 0 0 1 14-5l3 3m0-5v5h-5M20 14a8 8 0 0 1-14 5l-3-3m0 5v-5h5','M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20M2 12h20M12 2c-6 6-6 14 0 20M12 2c6 6 6 14 0 20','M3 4h14v11H3z M7 19h6M18 9h4v12h-4z','M12 2l9 4v6c0 5-5 9-9 10-4-1-9-5-9-10V6z M8 12l3 3 5-6'];
const menu=document.getElementById('moduleMenu');const links=sections.map((s,i)=>{const b=document.createElement('button');const svg=document.createElementNS('http://www.w3.org/2000/svg','svg');svg.setAttribute('viewBox','0 0 24 24');svg.setAttribute('aria-hidden','true');const p=document.createElementNS(svg.namespaceURI,'path');p.setAttribute('d',paths[i]);svg.append(p);const label=document.createElement('span');b.append(svg,label);b.onclick=()=>show(i);menu.append(b);return b});
const translations=[...document.querySelectorAll('[data-tr],[data-tr-placeholder]')].map(el=>({el,en:el.textContent,placeholder:el.getAttribute('placeholder')}));
function show(i){current=Math.max(0,Math.min(i,sections.length-1));if(!unlocked&&current>=2&&current<=7)current=1;sections.forEach((s,n)=>s.hidden=n!==current);links.forEach((b,n)=>{b.setAttribute('aria-current',String(n===current));b.disabled=!unlocked&&n>=2&&n<=7;});document.getElementById('step').textContent=(current+1)+' / '+sections.length+' — '+sections[current].querySelector('h2').textContent;document.getElementById('previous').disabled=current===0;document.getElementById('next').disabled=current===sections.length-1;}
function language(l){lang=l==='tr'?'tr':'en';document.documentElement.lang=lang;translations.forEach(({el,en,placeholder})=>{if(el.dataset.tr)el.textContent=lang==='tr'?el.dataset.tr:en;if(el.dataset.trPlaceholder)el.placeholder=lang==='tr'?el.dataset.trPlaceholder:placeholder});links.forEach((b,i)=>{b.lastChild.textContent=(lang==='tr'?tr:names)[i];sections[i].querySelector('h2').textContent=(i?'NightX ':'')+(lang==='tr'?tr:names)[i]});show(current);}
document.getElementById('previous').onclick=()=>show(current-1);document.getElementById('next').onclick=()=>show(current+1);
['nextAccount','nextDrive','nextPhotos','nextBackup','nextSync','nextWeb','nextDevices'].forEach((id,i)=>document.getElementById(id).onclick=()=>show(i+2));
document.getElementById('language').onchange=e=>language(e.target.value);
window.addEventListener('nightx-connected',()=>{unlocked=false;show(1)});language('en');show(1);

window.addEventListener('nightx-mfa-required',()=>show(8));

window.addEventListener('nightx-cloud-ready',()=>{unlocked=true;show(2)});
