export async function publishSync(db,uid,revision,payload){
 if(!Number.isSafeInteger(revision)||revision<0)throw Error('Invalid revision');
 const table=db.from('nightx_sync');
 const result=revision===0?await table.insert({owner_id:uid,revision:1,payload}).select('revision').single():await table.update({revision:revision+1,payload}).eq('owner_id',uid).eq('revision',revision).select('revision').maybeSingle();
 if(result.error){if(result.error.code==='23505')throw Error('Conflict: fetch latest revision');throw result.error}
 if(!result.data)throw Error('Conflict: fetch latest revision');
 return result.data.revision;
}
export function canAutoSync(enabled,visible,busy){return enabled&&visible&&!busy}
