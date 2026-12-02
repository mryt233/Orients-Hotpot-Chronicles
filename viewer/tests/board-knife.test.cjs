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
const find = id => scope.scenes.find(scene => scene.id === id);
const group = name => Object.assign(new THREE.Group(), {name});
const ctx = {modid:'orients_hotpot_chronicles',buildBlock:async id=>group(id),buildItem:async id=>group(id.split(':')[1])};

for (const [side, label, dx, dz] of [['south','南',0,1],['west','西',-1,0],['north','北',0,-1],['east','东',1,0]]) {
  test(`砧板朝${label}：空板、带食材的刀身和刀柄都在定稿位置`, async () => {
    const world = (px,y,pz) => new THREE.Vector3((dz*(px-8)+dx*(pz-8))/16, y/16-.5, (-dx*(px-8)+dz*(pz-8))/16);
    for (const food of ['empty','loin']) for (const foodSide of ['same','opposite']) {
      const {object} = await find('cutting_board_knife_preview').build(ctx, {facing:side,food,foodSide});
      object.updateMatrixWorld(true);
      const knife = object.getObjectByName('iron_kitchen_knife');
      assert.ok(knife);
      assert.ok(knife.localToWorld(new THREE.Vector3(8,3,.5).divideScalar(16)).distanceTo(world(12.9,1.75,5.7)) < 1e-7);
      assert.ok(knife.localToWorld(new THREE.Vector3(-5.5,-4.5,0).divideScalar(16)).distanceTo(world(13.49716601,10.30858505,6.82517321)) < 1e-7);
      assert.ok(knife.localToWorld(new THREE.Vector3(4.5,5.5,0).divideScalar(16)).distanceTo(world(12.37879149,3.09597696,3.7514909)) < 1e-7);
      assert.equal(!!object.getObjectByName('beef_loin'),food === 'loin');
    }
  });
}

test('普通砧板场景允许独立插刀或拔空，不改变菜品或其位置', async () => {
  for (const show of ['loin','empty']) for (const knife of ['stored','empty']) {
    const {object} = await find('cutting_board').build(ctx, {show,knife});
    assert.equal(!!object.getObjectByName('iron_kitchen_knife'),knife === 'stored');
    const food = object.getObjectByName('beef_loin');
    assert.equal(!!food,show === 'loin');
    if (food) assert.ok(food.getWorldPosition(new THREE.Vector3()).distanceTo(new THREE.Vector3(0,3/16+.02-.5,0)) < 1e-8);
  }
});
