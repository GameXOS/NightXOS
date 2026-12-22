export function albumName(name){const n=name.trim();if(!n||n.length>100)throw Error('Album name must contain 1–100 characters');return n}
export function validatePhoto(file){if(!file||file.size<=0||file.size>52428800||!['image/jpeg','image/png','image/webp','image/gif','image/avif'].includes(file.type))throw Error('Choose JPEG, PNG, WebP, GIF or AVIF up to 50 MiB');return file}
export function albumPhotos(rows,id){return rows.filter(r=>r.kind==='photo'&&(!id||r.album_id===id))}
