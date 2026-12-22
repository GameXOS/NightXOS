import {test} from 'node:test';import assert from 'node:assert/strict';import {deviceLabel,devicePlatform,touchDevice} from '../web/devices.mjs';
test('label validation',()=>{assert.equal(deviceLabel(' Tablet '),'Tablet');assert.throws(()=>deviceLabel(' '));assert.throws(()=>deviceLabel('x'.repeat(101)))});
test('platform detection',()=>{assert.equal(devicePlatform('Linux Android 17'),'Android');assert.equal(devicePlatform('Windows NT'),'Windows');assert.equal(devicePlatform('unknown'),'Unknown')});
test('touch requires selected device',async()=>{assert.equal(await touchDevice({},null),false);assert.equal(await touchDevice({rpc:async(n,p)=>{assert.equal(n,'nightx_touch_device');assert.equal(p.device_id,'id');return {data:true}}},'id'),true)});
