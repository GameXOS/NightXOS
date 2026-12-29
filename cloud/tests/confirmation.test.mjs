import {test} from 'node:test';import assert from 'node:assert/strict';import {confirmSession} from '../web/confirmation.mjs';
const ok=data=>({data,error:null});
const accounts={confirm:async()=>ok({})};
const auth=(level='aal1')=>({getSession:async()=>ok({session:{user:{id:'a'}}}),getUser:async()=>ok({user:{id:'a'}}),mfa:{getAuthenticatorAssuranceLevel:async()=>ok({currentLevel:level})}});
test('confirmed session requires MFA unless aal2',async()=>{assert.equal(await confirmSession(accounts,auth(),'a@example.com','12345678'),'mfa');assert.equal(await confirmSession(accounts,auth('aal2'),'a@example.com','12345678'),'ready')});
test('missing session routes to login',async()=>{assert.equal(await confirmSession(accounts,{getSession:async()=>ok({session:null})},'a@example.com','12345678'),'login')});
test('invalid code and mismatched user never route to cloud',async()=>{await assert.rejects(confirmSession({confirm:async()=>{throw Error('expired')}},auth(),'a@example.com','12345678'),/expired/);await assert.rejects(confirmSession(accounts,{...auth(),getUser:async()=>ok({user:{id:'b'}})},'a@example.com','12345678'),/Session/);});
