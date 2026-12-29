import {test} from 'node:test';
import assert from 'node:assert/strict';
import {createBackup,restoreBackup} from '../web/backup.mjs';
test('roundtrip',async()=>{const s={theme:'sapphire',grid:4};assert.deepEqual(await restoreBackup(JSON.stringify(await createBackup(s))),s)});
test('tamper rejection',async()=>{const b=await createBackup({theme:'rose'});b.payload='{}';await assert.rejects(restoreBackup(JSON.stringify(b)),/checksum/);});
test('reject unsupported settings',async()=>{await assert.rejects(createBackup({password:'secret'}));await assert.rejects(createBackup({theme:'unknown'}));});
