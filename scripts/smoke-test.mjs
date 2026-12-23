const BASE = process.env.API_BASE || 'http://127.0.0.1:8080';
const testerName = 'tester' + String(Date.now()).slice(-6);
let pass = 0, fail = 0;
const results = [];

async function call(method, path, { token, body } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers['Authorization'] = 'Bearer ' + token;
  const res = await fetch(BASE + path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  let json = null;
  try { json = await res.json(); } catch (e) { /* ignore */ }
  return { status: res.status, json };
}

function check(name, cond, extra = '') {
  if (cond) { pass++; results.push(`PASS  ${name} ${extra}`); }
  else { fail++; results.push(`FAIL  ${name} ${extra}`); }
}

// 1. public master data
let r = await call('GET', '/api/scenic/list?page=1&size=3');
check('scenic list', r.status === 200 && r.json?.data?.records?.length === 3, `total=${r.json?.data?.total}`);

r = await call('GET', '/api/category/list');
check('category list', r.status === 200 && r.json.data.length === 20);
r = await call('GET', '/api/tag/list');
check('tag list', r.status === 200 && r.json.data.length === 8);
r = await call('GET', '/api/scenic/list?categoryId=1');
check('scenic filter categoryId', r.status === 200, `records=${r.json?.data?.records?.length}`);

// 2. guide list + filters + sort
r = await call('GET', '/api/guide/list?page=1&size=5');
check('guide list public', r.status === 200 && r.json.data.total === 8, `total=${r.json?.data?.total}`);
check('guide list default PUBLISHED', (r.json.data.records || []).every(g => g.status === 'PUBLISHED'));
check('guide list has tags/author', r.json.data.records[0]?.tags?.length > 0 && !!r.json.data.records[0]?.authorNickname);

r = await call('GET', '/api/guide/list?keyword=瑗挎箹');
check('guide keyword search', r.status === 200 && r.json.data.total >= 1, `total=${r.json.data.total}`);
r = await call('GET', '/api/guide/list?budgetLevel=ECONOMY');
check('guide budgetLevel filter', r.status === 200 && r.json.data.records.every(g => g.budgetLevel === 'ECONOMY'), `total=${r.json.data.total}`);
r = await call('GET', '/api/guide/list?timeType=WEEKEND');
check('guide timeType filter', r.status === 200 && r.json.data.records.every(g => g.timeType === 'WEEKEND'), `total=${r.json.data.total}`);
r = await call('GET', '/api/guide/list?sort=hot');
const views = r.json.data.records.map(g => g.views);
check('guide sort hot', r.status === 200 && views.every((v, i) => i === 0 || views[i - 1] >= v), `top views=${views.slice(0, 3).join(',')}`);

// 3. auth
r = await call('POST', '/api/auth/login', { body: { username: 'demo', password: '123456' } });
check('demo login', r.status === 200 && !!r.json.data.token);
const demoToken = r.json?.data?.token;
r = await call('POST', '/api/auth/login', { body: { username: 'demo', password: 'wrongpass' } });
check('wrong password rejected', r.status === 400 && r.json.code === 400, `msg=${r.json?.message}`);
r = await call('GET', '/api/auth/me', { token: demoToken });
check('auth me', r.status === 200 && r.json.data.username === 'demo' && r.json.data.role === 'USER');

r = await call('POST', '/api/auth/register', { body: { username: testerName, password: '123456', nickname: '娴嬭瘯鐢ㄦ埛' } });
check('register new user', r.status === 200 && !!r.json.data.token);
const testerToken = r.json?.data?.token;
r = await call('POST', '/api/auth/register', { body: { username: testerName, password: '123456' } });
check('duplicate register rejected', r.status === 400, `msg=${r.json?.message}`);
r = await call('POST', '/api/auth/register', { body: { username: 'ab', password: '123456' } });
check('register validation', r.status === 400, `msg=${r.json?.message}`);

// 4. recommendation
r = await call('GET', '/api/recommend/guides?limit=3');
check('recommend guest -> HOT', r.status === 200 && r.json.data.strategy === 'HOT' && r.json.data.items.length === 3, `reason=${r.json?.data?.reason}`);
r = await call('GET', '/api/recommend/guides?limit=3', { token: testerToken });
check('recommend new user -> HOT (cold start)', r.status === 200 && r.json.data.strategy === 'HOT', `reason=${r.json?.data?.reason}`);
r = await call('GET', '/api/recommend/guides?limit=4', { token: demoToken });
check('recommend demo -> PERSONALIZED', r.status === 200 && r.json.data.strategy === 'PERSONALIZED' && r.json.data.items.length > 0, `reason=${r.json?.data?.reason}`);
const recItems = r.json?.data?.items || [];
check('recommend excludes interacted guides', recItems.every(g => ![1, 3, 4].includes(g.id)), `ids=${recItems.map(g => g.id).join(',')}`);

// 5. guide detail + favorite + comment + read
let detail = await call('GET', '/api/guide/1', { token: demoToken });
check('guide detail', detail.status === 200 && detail.json.data.favorited === true && detail.json.data.routeNodes.length >= 3, `favorited=${detail.json?.data?.favorited}`);
const beforeViews = detail.json.data.views;
detail = await call('GET', '/api/guide/1', { token: demoToken });
check('detail increments views', detail.json.data.views === beforeViews + 1, `views=${detail.json.data.views}`);
r = await call('GET', '/api/guide/1');
check('guest detail ok', r.status === 200 && r.json.data.favorited === false);

r = await call('POST', '/api/guide/5/favorite', { token: demoToken });
check('favorite toggle on', r.status === 200 && r.json.data.favorited === true, `favCount=${r.json?.data?.favoriteCount}`);
r = await call('DELETE', '/api/guide/5/favorite', { token: demoToken });
check('favorite toggle off', r.status === 200 && r.json.data.favorited === false);

r = await call('POST', '/api/guide/1/comment', { token: demoToken, body: { content: '鍐欏緱寰堝疄鐢紝鏀惰棌浜嗭紒' } });
check('add comment', r.status === 200 && r.json.data.content.includes('瀹炵敤'), `id=${r.json?.data?.id}`);
const newCommentId = r.json?.data?.id;
r = await call('GET', '/api/guide/1/comments');
check('comment list', r.status === 200 && r.json.data.total >= 1);

r = await call('POST', '/api/guide/1/read', { token: demoToken, body: { duration: 300, isFullRead: 1 } });
check('record read', r.status === 200);

// 6. create guide (pending), owner sees, guest not, admin audit
const guideBody = {
  title: '鑷姩鍖栧啋鐑熸祴璇曟敾鐣?, coverImage: '', destination: '鏉窞', scenicSpotId: 1, days: 2,
  season: 'SPRING', budgetLevel: 'COMFORT', budgetMin: 500, budgetMax: 1000, travelType: 'COUPLE',
  timeType: 'WEEKEND', summary: '鍐掔儫娴嬭瘯鐢?, content: '<p>娴嬭瘯姝ｆ枃</p>', tagIds: [1, 4],
  routeNodes: [{ seq: 1, name: '鏂ˉ', description: '娴嬭瘯鑺傜偣', duration: '1灏忔椂', cost: 0, tips: 'test' }]
};
r = await call('POST', '/api/guide', { token: testerToken, body: guideBody });
check('create guide', r.status === 200 && typeof r.json.data === 'number', `id=${r.json?.data}`);
const newGuideId = r.json?.data;
r = await call('GET', `/api/guide/${newGuideId}`, { token: testerToken });
check('pending guide visible to owner', r.status === 200 && r.json.data.status === 'PENDING' && r.json.data.routeNodes?.length === 1);
r = await call('GET', `/api/guide/${newGuideId}`);
check('pending guide hidden from guest', r.status === 404);
r = await call('GET', `/api/admin/stats`, { token: testerToken });
check('non-admin blocked from admin api', r.status === 403, `status=${r.status}`);

r = await call('POST', '/api/auth/login', { body: { username: 'admin', password: 'admin123' } });
const adminToken = r.json?.data?.token;
check('admin login', r.status === 200 && r.json.data.user.role === 'ADMIN');
r = await call('GET', '/api/admin/stats', { token: adminToken });
check('admin stats', r.status === 200 && r.json.data.guideCount >= 9 && r.json.data.pendingCount >= 1, JSON.stringify(r.json?.data));

r = await call('PUT', `/api/admin/guide/${newGuideId}/audit`, { token: adminToken, body: { status: 'PUBLISHED' } });
check('admin audit publish', r.status === 200);
r = await call('GET', `/api/guide/${newGuideId}`);
check('audited guide publicly visible', r.status === 200 && r.json.data.status === 'PUBLISHED');

// 7. update + delete my guide
r = await call('PUT', `/api/guide/${newGuideId}`, { token: testerToken, body: { ...guideBody, title: '鍐掔儫娴嬭瘯鏀荤暐锛堝凡缂栬緫锛? } });
check('owner edit guide', r.status === 200);
r = await call('GET', `/api/guide/${newGuideId}`, { token: testerToken });
check('edited guide back to PENDING after audit publish', r.status === 200 && r.json?.data?.status === 'PENDING', `status=${r.json?.data?.status}`);
r = await call('DELETE', `/api/guide/${newGuideId}`, { token: testerToken });
check('owner delete guide', r.status === 200);
r = await call('GET', `/api/guide/${newGuideId}`);
check('deleted guide 404', r.status === 404);

// 8. permissions
r = await call('POST', '/api/guide', { body: guideBody });
check('post guide without token -> 401/403', r.status === 401 || r.status === 403, `status=${r.status}`);
r = await call('GET', '/api/guide/my', { token: testerToken });
check('my guides auth required', r.status === 200);
r = await call('GET', '/api/guide/my');
check('my guides guest rejected', r.status === 401 || r.status === 403, `status=${r.status}`);

console.log(results.join('\n'));
console.log(`\n===== PASS ${pass} / FAIL ${fail} =====`);
process.exit(fail > 0 ? 1 : 0);

