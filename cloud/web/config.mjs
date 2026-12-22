// Set these to the project's public endpoint and publishable key before deployment.
export const cloudConfig=Object.freeze({url:'',publishableKey:''});
export function validateConfig(url,key){const u=new URL(url);if(u.protocol!=='https:'||!u.hostname.endsWith('.supabase.co')||u.username||u.password||u.port||u.pathname!=='/'||u.search||u.hash)throw Error('Invalid Supabase project URL');if(!/^sb_publishable_[A-Za-z0-9_-]+$/.test(key))throw Error('Publishable key required');return {url:u.origin,key};}
