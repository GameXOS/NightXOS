export function folderPath(parent,name){
 name=name.trim();
 if(!/^[A-Za-z0-9_-]{1,80}$/.test(name))throw Error('Use 1–80 letters, numbers, underscores or hyphens');
 if(parent&&!/^[A-Za-z0-9_-]+(\/[A-Za-z0-9_-]+)*$/.test(parent))throw Error('Invalid parent');
 const path=parent?parent+'/'+name:name;
 if(path.length>512)throw Error('Folder path too long');
 return path;
}
export function visibleFolders(rows,parent){
 const prefix=parent?parent+'/':'';
 return rows.filter(r=>r.path.startsWith(prefix)&&r.path.slice(prefix.length).length>0&&!r.path.slice(prefix.length).includes('/'));
}
export function visibleItems(rows,parent){return rows.filter(r=>(r.folder_path||'')===parent);}
export function ownedPath(uid,path){return typeof uid==='string'&&uid.length>0&&typeof path==='string'&&path.startsWith(uid+'/')&&!path.split('/').some(x=>x==='..'||x==='.'||!x);}
