// 作者：mryt233。配置预览使用查看器的六参数前景回调，长提示需要折行。
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const src = fs.readFileSync(path.join(__dirname, '../screens.js'), 'utf8')
  .replace('import { F, playerInventory } from "/gui.js";', 'const F = {}; const playerInventory = () => [];')
  .replace('export default ', 'return ');
const lang = JSON.parse(fs.readFileSync(path.join(__dirname,
  '../../common/src/main/resources/assets/orients_hotpot_chronicles/lang/zh_cn.json'), 'utf8'));

async function configScreen() {
  const screens = await vm.runInNewContext(`(async () => {${src}\n})()`, {
    URLSearchParams, location: { hash: '#p=mod' },
    fetch: async () => ({ ok: true, json: async () => ({ recipes: [], itemTags: {} }) }),
  });
  return screens.find(s => s.id === 'config');
}

// mryt233 改：远端刷新不能丢本机尚未提交的输入，也不能保留只读项的编辑器。
test('远程重排保留备菜架输入，空串沿用原值，越界仍拒存', async () => {
  const screen = await configScreen();
  const key = 'rack.rack_max_visual_items';
  const s = { tab: 'advanced', expanded: ['rack'], connection: 'remote', editing: 'rack.override_max_stack' };
  const g = { tr: k => lang[k] || k, width: t => t.length * 8, wrap: t => [t],
    text() {}, fill() {}, item() {}, enableScissor() {}, disableScissor() {} };
  const draw = () => screen.background(g, s, ...screen.size, 0);
  draw();
  assert.equal(s.editing, null);
  for (const text of ['9', '17', '']) {
    s.editing = key;
    s.typed = text;
    delete s._groups;
    draw();
    assert.equal(s.editing, key);
    assert.equal(s.typed, text);
    screen.key(s, { key: 'Enter' });
    assert.equal(s.values[key], 9);
    assert.equal(s.bad[key], text === '17' ? text : undefined);
  }
});

// mryt233 改：用实际点击命中表复测红字重入、持续提示和失败示例。
test('标红后能原框纠正，拒存提示随纠正消失，写入错误不暴露路径', async () => {
  const screen = await configScreen();
  const state = { tab: 'common', particles: 100, saveResult: 'failed' };
  const [w, h] = screen.size;
  const drawn = [];
  const g = {
    tr: (k, v) => (lang[k] || k).replace('%s', v), width: t => t.length * 8,
    wrap: t => [t], text: t => drawn.push(t), fill() {}, item() {}, enableScissor() {}, disableScissor() {},
  };
  function draw() { drawn.length = 0; screen.background(g, state, w, h, 0); }
  function click(a) { assert.ok(screen.click(state, a.x + a.w / 2, a.y + a.h / 2)); draw(); }
  draw();
  const box = state._acts.find(a => a.w >= 56 && a.h === 16);
  click(box);
  const key = state.editing;
  assert.ok(key);
  state.typed = '-1';
  click(state._acts.at(-3));
  draw();
  assert.ok(drawn.includes(lang['text.orients_hotpot_chronicles.config.msg.invalid'] + ' · ' + state._fields[key].name));
  click(box);
  assert.equal(state.typed, '-1');
  assert.equal(state.editing, key);
  state.typed = '2';
  screen.key(state, { key: 'Enter' }); draw();
  assert.equal(state.values[key], 2);
  assert.equal(state._noticeHeight, 0);
  click(state._acts.at(-3));
  assert.ok(state._saveNotice.includes(lang['text.orients_hotpot_chronicles.config.msg.write_retry']));
});

test('设置页按实际查看器回调显示长帮助，移出画布后清空', async () => {
  const screen = await configScreen();
  const [w, h] = screen.size;
  const state = { tab: 'common', modeDrawer: true, particles: 100 };
  const tips = [];
  const g = {
    tr: k => lang[k] || k, width: t => t.length * 8,
    wrap(t, width) { return t.match(new RegExp(`.{1,${Math.floor(width / 8)}}`, 'g')) || []; },
    text() {}, fill() {}, item() {}, enableScissor() {}, disableScissor() {},
    tooltip(...args) { tips.push(args); },
  };
  function frame(mouse) {
    screen.background(g, state, w, h, 0);
    screen.foreground(g, state, w, [], 0, mouse);
  }
  const mouse = [124, 209]; // 模式抽屉第三项，独立作物替代打草
  frame(mouse);
  frame(mouse);
  assert.equal(tips.length, 1);
  const [lines, x, y, tipW, tipH] = tips[0];
  assert.deepEqual([x, y, tipW, tipH], [...mouse, w, h]);
  assert.ok(lines.length > 3);
  assert.equal(lines.slice(0, -2).join(''), lang['text.orients_hotpot_chronicles.config.help.mode_crops_replace_grass']);
  assert.ok(lines.slice(0, -2).every(line => g.width(line) <= 200));
  frame(null);
  frame(mouse);
  assert.equal(tips.length, 1);
});
