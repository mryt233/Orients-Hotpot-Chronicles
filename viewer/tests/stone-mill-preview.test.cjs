// 作者：mryt233
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const path = require('node:path');
const test = require('node:test');
const vm = require('node:vm');
const THREE = require('../../../viewer/node_modules/three');

const viewer = path.join(__dirname, '..');
const namespace = 'orients_hotpot_chronicles';
const modelDir = path.join(viewer, '..', 'common/src/main/resources/assets', namespace, 'models');
const script = readFileSync(path.join(viewer, 'animations.js'), 'utf8')
  .replace(/^import .*$/gm, '')
  .replace('export const blockExtras', 'const blockExtras')
  .replace('export default [', 'globalThis.scenes = [');
const readJson = (p) => JSON.parse(readFileSync(p, 'utf8'));

function fixture() {
  const calls = { models: [], raw: [], geometry: [] };
  const scope = vm.createContext({
    THREE,
    mc: (n) => n - .5,
    BoxBatch: THREE.Group,
    Particles: THREE.Group,
    fetch: async (url) => {
      calls.geometry.push(url);
      return { ok: true, json: async () => readJson(path.join(viewer, 'stone_mill_pixel_preview.json')) };
    },
  });
  vm.runInContext(script, scope, { filename: 'animations.js' });
  const ctx = {
    modid: namespace, projectId: 'mod',
    buildModel: async (id) => {
      calls.models.push(id);
      const group = new THREE.Group();
      group.userData.source = readJson(path.join(modelDir, `${id.split(':')[1]}.json`));
      return group;
    },
    buildElements: async (model) => {
      calls.raw.push(model);
      return new THREE.Group();
    },
    buildItem: async () => new THREE.Group(),
  };
  return { calls, ctx, scene: scope.scenes.find((it) => it.id === 'stone_mill_preview') };
}

test('整像素小石磨预览保留下盘石心、上磨盘和木柄的折叠侧面贴图', async () => {
  const { calls, ctx, scene } = fixture();
  const { object } = await scene.build(ctx, { shape: 'aligned', kind: 'dry' });
  assert.deepEqual(calls.models, [`${namespace}:block/stone_mill_base`, `${namespace}:block/stone_mill_top`]);
  assert.equal(calls.raw.length, 0);
  assert.equal(calls.geometry.length, 1, '只取环槽和出口坐标，不取裸模型作为预览');
  const [base, top] = object.children[0].children;
  const tallParts = model => model.elements.filter(element => element.to[1] > 16);
  const stoneCore = tallParts(base.userData.source);
  const raisedTop = tallParts(top.userData.source);
  assert.ok(stoneCore.some(e => e.faces.south.texture === '#stone'));
  assert.ok(raisedTop.some(e => e.faces.south.texture === '#stone'));
  assert.ok(raisedTop.some(e => e.faces.south.texture === '#wood'));
  for (const e of [...stoneCore, ...raisedTop]) {
    for (const face of ['north', 'east', 'south', 'west']) {
      const { uv } = e.faces[face];
      assert.ok(uv.every(v => Number.isFinite(v) && v >= 0 && v <= 16));
      assert.equal(uv[3] - uv[1], e.to[1] - e.from[1], '侧面按实际高度取像素，不拉伸');
    }
  }
});

test('上一版小数轮廓只用旧预览几何，不替换成游戏里的高架', async () => {
  const { calls, ctx, scene } = fixture();
  await scene.build(ctx, { shape: 'fractional', kind: 'dry' });
  assert.equal(calls.models.length, 0);
  assert.equal(calls.geometry.length, 0);
  assert.equal(calls.raw.length, 2);
  for (const model of calls.raw) assert.ok(model.elements.every(e => e.to[1] <= 16));
});
