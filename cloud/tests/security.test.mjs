import {test} from 'node:test';import assert from 'node:assert/strict';import {encryptBackup,decryptBackup,requireAal2} from '../web/security.mjs';
test('MFA gate',()=>{assert.throws(()=>requireAal2('aal1'));assert.doesNotThrow(()=>requireAal2('aal2'))});
test('encrypted roundtrip and wrong password',async()=>{const b=await encryptBackup('test data','long-password-123');assert.equal(await decryptBackup(b,'long-password-123'),'test data');await assert.rejects(decryptBackup(b,'wrong-password-123'));});
