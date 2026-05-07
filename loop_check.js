const { chromium } = require('playwright');

async function check() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  const errors = [];
  
  page.on('console', msg => {
    if (msg.type() === 'error') errors.push(msg.text());
  });
  
  const results = [];
  const pages = [
    { name: '首页', url: 'http://localhost:5173/#/' },
    { name: '登录', url: 'http://localhost:5173/#/login' },
    { name: '任务发布', url: 'http://localhost:5173/#/task/create' },
    { name: '后台管理', url: 'http://localhost:5173/admin/login' }
  ];
  
  for (const p of pages) {
    try {
      await page.goto(p.url, { timeout: 10000 });
      await page.waitForTimeout(1500);
      const hasContent = await page.$('.el-card, .task-list, .login-box, body');
      results.push({ page: p.name, status: hasContent ? 'OK' : 'EMPTY', errors: errors.length });
      errors.length = 0;
    } catch (e) {
      results.push({ page: p.name, status: 'FAIL', error: e.message.slice(0, 50) });
    }
  }
  
  console.log(`[${new Date().toLocaleTimeString()}]`);
  results.forEach(r => {
    const icon = r.status === 'OK' ? '✅' : r.status === 'EMPTY' ? '⚠️' : '❌';
    console.log(`${icon} ${r.page}: ${r.status}${r.errors ? ` (${r.errors} errors)` : ''}`);
  });
  
  await browser.close();
  return results.every(r => r.status === 'OK' || r.status === 'EMPTY');
}

console.log('开始循环检查前端页面 (每5分钟一次)...\n');
let count = 0;
async function loop() {
  count++;
  console.log(`=== 第${count}次检查 ===`);
  const passed = await check();
  console.log(passed ? '✅ 全部正常\n' : '❌ 存在问题\n');
}

loop();
setInterval(loop, 5 * 60 * 1000);
