export function deviceLabel(value){const s=value.trim();if(!s||s.length>100)throw Error('Enter a device name of 1–100 characters');return s}
export function devicePlatform(ua){if(/Android/i.test(ua))return 'Android';if(/iPhone|iPad/i.test(ua))return 'iOS';if(/Windows/i.test(ua))return 'Windows';if(/Macintosh/i.test(ua))return 'macOS';if(/Linux/i.test(ua))return 'Linux';return 'Unknown'}
export async function touchDevice(db,id){if(!id)return false;const r=await db.rpc('nightx_touch_device',{device_id:id});if(r.error)throw r.error;return r.data===true}
