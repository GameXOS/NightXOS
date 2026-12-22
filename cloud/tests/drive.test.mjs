import {test} from 'node:test';
import assert from 'node:assert/strict';
import {folderPath,visibleFolders,visibleItems,ownedPath} from '../web/drive.mjs';
test('folder validation',()=>{assert.equal(folderPath('docs','work'),'docs/work');for(const n of ['..','a/b','','a\\b'])assert.throws(()=>folderPath('',n));});
test('direct children only',()=>{assert.deepEqual(visibleFolders([{path:'a'},{path:'a/b'},{path:'ab'}],'a'),[{path:'a/b'}]);assert.deepEqual(visibleItems([{folder_path:null},{folder_path:'a'}],''),[{folder_path:null}]);});
test('owner namespace',()=>{assert.equal(ownedPath('a','a/id/file'),true);for(const p of ['ab/id/file','a/../b','a//b'])assert.equal(ownedPath('a',p),false);});
