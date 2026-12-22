import {test} from 'node:test';
import assert from 'node:assert/strict';
import {albumName,validatePhoto,albumPhotos} from '../web/photos.mjs';
test('album names',()=>{assert.equal(albumName(' Holiday '),'Holiday');assert.throws(()=>albumName(' '));});
test('photo types and limits',()=>{assert.equal(validatePhoto({type:'image/png',size:10}).size,10);for(const f of [{type:'image/svg+xml',size:10},{type:'image/png',size:0},{type:'image/jpeg',size:52428801}])assert.throws(()=>validatePhoto(f));});
test('album filter excludes nonphotos',()=>{assert.deepEqual(albumPhotos([{kind:'photo',album_id:'a'},{kind:'drive',album_id:'a'},{kind:'photo',album_id:'b'}],'a'),[{kind:'photo',album_id:'a'}]);});
