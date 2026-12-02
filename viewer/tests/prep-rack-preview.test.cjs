// 作者：mryt233
const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const THREE = require('../../../viewer/node_modules/three');

const source = fs.readFileSync(path.join(__dirname, '../animations.js'), 'utf8')
  .replace(/^import .*$/gm, '').replace('export const blockExtras', 'const blockExtras')
  .replace('export default [', 'globalThis.scenes = [');
const scope = vm.createContext({THREE, mc: y => y - .5});
vm.runInContext(source, scope);
const scene = scope.scenes.find(s => s.id === 'prep_racks');
function blockFixture(id) {
  const mesh = new THREE.Mesh(new THREE.BoxGeometry(1, 1, 1));
  mesh.name = id;
  return mesh;
}
for (const budget of [1, 2, 4]) test(`方块缩略遵守本机 ${budget} 件预算，双钩和专用模型仍单显`, async () => {
  const ctx = {modid: 'orients_hotpot_chronicles', buildBlock: async () => new THREE.Group(), buildItem: async id => blockFixture(id)};
  const {object} = await scene.build(ctx, {samples:'cubes', visual:budget, facing:'south', table:'ground', mount:'wall'});
  const meshes = [];
  object.traverse(o => { if (o.isMesh) meshes.push(o); });
  // 桌面架与多层架上各放四堆，数量依次为 1、2、3、4。
  const cubes = meshes.filter(m => ['minecraft:stone','minecraft:oak_planks'].includes(m.name));
  assert.equal(cubes.length, 2*[1,2,3,4].reduce((sum,n) => sum + Math.min(n,budget),0));
  assert.equal(meshes.filter(m => m.name.endsWith(':wooden_vat')).length, 1);
  assert.equal(meshes.filter(m => m.name.endsWith(':cloth_apron')).length, 1);
  object.updateMatrixWorld(true);
  const boxes = cubes.map(m => new THREE.Box3().setFromObject(m));
  for (let i=0; i<boxes.length; i++) for (let j=0; j<i; j++) assert.ok(!boxes[i].intersectsBox(boxes[j]));
});
