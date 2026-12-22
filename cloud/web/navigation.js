const sections=[...document.querySelectorAll('section')];let current=0;
const menu=document.getElementById('moduleMenu');const links=sections.map((s,i)=>{const b=document.createElement('button');b.textContent=s.querySelector('h2').textContent.replace('NightX ','');b.onclick=()=>show(i);menu.append(b);return b});
function show(i){current=Math.max(0,Math.min(i,sections.length-1));sections.forEach((s,n)=>s.hidden=n!==current);links.forEach((b,n)=>b.setAttribute('aria-current',String(n===current)));document.getElementById('step').textContent=(current+1)+' / '+sections.length+' — '+sections[current].querySelector('h2').textContent;document.getElementById('previous').disabled=current===0;document.getElementById('next').disabled=current===sections.length-1;}
document.getElementById('previous').onclick=()=>show(current-1);
document.getElementById('next').onclick=()=>show(current+1);
document.getElementById('nextAccount').onclick=()=>show(sections.findIndex(s=>s.querySelector('h2').textContent.startsWith('NightX Drive')));
document.getElementById('nextDrive').onclick=()=>show(sections.findIndex(s=>s.querySelector('h2').textContent==='NightX Photos'));
document.getElementById('nextPhotos').onclick=()=>show(sections.findIndex(s=>s.querySelector('h2').textContent==='NightX Backup'));
document.getElementById('nextBackup').onclick=()=>show(sections.findIndex(s=>s.querySelector('h2').textContent==='NightX Sync'));
document.getElementById('nextSync').onclick=()=>show(sections.findIndex(s=>s.querySelector('h2').textContent==='NightX Web'));
document.getElementById('nextWeb').onclick=()=>show(sections.findIndex(s=>s.querySelector('h2').textContent==='NightX Devices'));
document.getElementById('nextDevices').onclick=()=>show(sections.findIndex(s=>s.querySelector('h2').textContent==='NightX Security'));
show(0);
