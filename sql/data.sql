-- =====================================================================
-- 旅游攻略系统 基础数据脚本（分类 / 标签 / 景区 / 景区-标签关联）
-- 说明：本脚本只包含不依赖用户的“主数据”。
--      演示用管理员与普通用户、示例攻略由后端启动时的 DataInitializer 自动创建，
--      密码经 BCrypt 加密，因此不在此处硬编码密码哈希。
-- =====================================================================
USE travel_guide;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. 景区分类（四个维度）
-- ---------------------------------------------------------------------
INSERT INTO category (name, type, sort) VALUES
('华东', 'REGION', 1),
('华北', 'REGION', 2),
('华南', 'REGION', 3),
('华中', 'REGION', 4),
('西南', 'REGION', 5),
('西北', 'REGION', 6),

('自然风光', 'SCENIC_TYPE', 1),
('历史古迹', 'SCENIC_TYPE', 2),
('主题乐园', 'SCENIC_TYPE', 3),
('城市休闲', 'SCENIC_TYPE', 4),
('古镇乡村', 'SCENIC_TYPE', 5),

('亲子家庭', 'AUDIENCE', 1),
('情侣约会', 'AUDIENCE', 2),
('朋友结伴', 'AUDIENCE', 3),
('独自旅行', 'AUDIENCE', 4),

('春', 'SEASON', 1),
('夏', 'SEASON', 2),
('秋', 'SEASON', 3),
('冬', 'SEASON', 4),
('四季皆宜', 'SEASON', 5);

-- ---------------------------------------------------------------------
-- 2. 特点标签
-- ---------------------------------------------------------------------
INSERT INTO tag (name, sort) VALUES
('自然风光', 1),
('人文历史', 2),
('亲子游玩', 3),
('摄影打卡', 4),
('休闲度假', 5),
('美食探店', 6),
('徒步探险', 7),
('网红夜景', 8);

-- ---------------------------------------------------------------------
-- 3. 景区基础信息
-- ---------------------------------------------------------------------
INSERT INTO scenic_spot
(name, category_id, region, summary, open_time, ticket_info, traffic, tips, cover_image, views)
VALUES
('西湖风景名胜区', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='自然风光'),
 '浙江杭州', '西湖三面环山、一面临城，以“苏堤春晓”“断桥残雪”等西湖十景闻名，是全国少有的免费开放的世界文化遗产景区。',
 '全天开放（部分小景点 8:00-17:30）', '主景区免费，雷峰塔约40元，游船另计',
 '地铁1号线龙翔桥站步行可达；杭州东站乘地铁约25分钟', '节假日人流大，建议清晨游览；春秋最佳', '/images/scenic/xihu.jpg', 1280),

('故宫博物院', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='历史古迹'),
 '北京', '明清两代皇家宫殿，世界现存规模最大、保存最完整的木质结构古建筑群，藏品逾186万件。',
 '8:30-17:00（周一闭馆，旺季延长）', '旺季60元 / 淡季40元，需提前实名预约',
 '地铁1号线天安门东站步行约10分钟', '需提前7天线上预约，建议预留3-4小时', '/images/scenic/gugong.jpg', 1560),

('九寨沟风景名胜区', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='自然风光'),
 '四川阿坝', '以翠海、叠瀑、彩林、雪峰、藏情“五绝”著称的高原湖泊群，被称为“人间仙境”。',
 '7:00-18:00（旺季）', '旺季门票169元 + 观光车90元',
 '成都茶店子客运站乘班车约8小时；或飞九寨黄龙机场', '海拔较高注意高原反应；秋季彩林最美', '/images/scenic/jiuzhaigou.jpg', 980),

('鼓浪屿', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='城市休闲'),
 '福建厦门', '世界文化遗产，岛上中西合璧的历史建筑群与钢琴文化闻名，适合慢节奏漫步。',
 '全天（轮渡运营 7:00-21:00 左右）', '上岛轮渡往返35元，部分景点单独收费',
 '厦门邮轮中心厦鼓码头乘轮渡约20分钟', '需提前购轮渡票；岛内步行为主，穿舒适鞋', '/images/scenic/gulangyu.jpg', 860),

('黄山风景区', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='自然风光'),
 '安徽黄山', '以奇松、怪石、云海、温泉、冬雪“五绝”著称，世界文化与自然双遗产。',
 '6:30-17:30', '旺季190元 / 淡季150元，索道另计',
 '黄山北站乘旅游专线约1小时', '建议两日游看日出；山上气温低需带外套', '/images/scenic/huangshan.jpg', 1120),

('张家界国家森林公园', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='自然风光'),
 '湖南张家界', '中国第一个国家森林公园，石英砂岩峰林地貌，《阿凡达》取景灵感地。',
 '7:00-18:00', '旺季228元（4天有效）',
 '张家界西站/汽车站乘专线约40分钟', '景区较大建议3天，穿防滑鞋', '/images/scenic/zhangjiajie.jpg', 1320),

('大理古城', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='古镇乡村'),
 '云南大理', '苍山洱海之间的千年古城，白族风情与慢生活兼得，环洱海骑行热门地。',
 '全天', '古城免费，崇圣寺三塔等景点单独购票',
 '大理站乘公交/打车约30分钟', '紫外线强注意防晒；环洱海建议租电动车', '/images/scenic/dali.jpg', 760),

('三亚亚龙湾', (SELECT id FROM category WHERE type='SCENIC_TYPE' AND name='城市休闲'),
 '海南三亚', '热带滨海度假胜地，海水清澈、沙滩细软，适合亲子与情侣度假。',
 '全天', '沙滩免费，周边景点单独收费',
 '三亚凤凰机场打车约40分钟', '夏季注意防晒防暑；避开台风季', '/images/scenic/sanya.jpg', 920);

-- ---------------------------------------------------------------------
-- 4. 景区-标签 关联
-- ---------------------------------------------------------------------
INSERT INTO scenic_spot_tag (scenic_spot_id, tag_id)
SELECT s.id, t.id FROM scenic_spot s, tag t WHERE
  (s.name='西湖风景名胜区' AND t.name IN ('自然风光','人文历史','摄影打卡','休闲度假')) OR
  (s.name='故宫博物院'     AND t.name IN ('人文历史','摄影打卡')) OR
  (s.name='九寨沟风景名胜区' AND t.name IN ('自然风光','摄影打卡','徒步探险')) OR
  (s.name='鼓浪屿'         AND t.name IN ('人文历史','摄影打卡','美食探店','休闲度假')) OR
  (s.name='黄山风景区'     AND t.name IN ('自然风光','摄影打卡','徒步探险')) OR
  (s.name='张家界国家森林公园' AND t.name IN ('自然风光','摄影打卡','徒步探险')) OR
  (s.name='大理古城'       AND t.name IN ('人文历史','摄影打卡','休闲度假','美食探店')) OR
  (s.name='三亚亚龙湾'     AND t.name IN ('亲子游玩','休闲度假','摄影打卡'));

-- ---------------------------------------------------------------------
-- 5. 景区相册（多张图片：封面 + 各景点/行程节点配图）
-- ---------------------------------------------------------------------
UPDATE scenic_spot SET images = '/images/scenic/xihu.jpg,/images/nodes/xihu/1.jpg,/images/nodes/xihu/5.jpg,/images/nodes/xihu/6.jpg,/images/nodes/xihu/8.jpg,/images/nodes/xihu/9.jpg' WHERE name='西湖风景名胜区';
UPDATE scenic_spot SET images = '/images/scenic/gugong.jpg,/images/nodes/gugong/1.jpg,/images/nodes/gugong/2.jpg,/images/nodes/gugong/5.jpg,/images/nodes/gugong/9.jpg' WHERE name='故宫博物院';
UPDATE scenic_spot SET images = '/images/scenic/jiuzhaigou.jpg,/images/nodes/jiuzhaigou/2.jpg,/images/nodes/jiuzhaigou/3.jpg,/images/nodes/jiuzhaigou/4.jpg,/images/nodes/jiuzhaigou/5.jpg,/images/nodes/jiuzhaigou/7.jpg' WHERE name='九寨沟风景名胜区';
UPDATE scenic_spot SET images = '/images/scenic/gulangyu.jpg,/images/nodes/gulangyu/3.jpg,/images/nodes/gulangyu/4.jpg,/images/nodes/gulangyu/5.jpg,/images/nodes/gulangyu/6.jpg' WHERE name='鼓浪屿';
UPDATE scenic_spot SET images = '/images/scenic/huangshan.jpg,/images/nodes/huangshan/2.jpg,/images/nodes/huangshan/4.jpg,/images/nodes/huangshan/5.jpg,/images/nodes/huangshan/7.jpg,/images/nodes/huangshan/9.jpg' WHERE name='黄山风景区';
UPDATE scenic_spot SET images = '/images/scenic/sanya.jpg,/images/nodes/sanya/2.jpg,/images/nodes/sanya/3.jpg,/images/nodes/sanya/7.jpg,/images/nodes/sanya/8.jpg' WHERE name='三亚亚龙湾';
UPDATE scenic_spot SET images = '/images/scenic/zhangjiajie.jpg,/images/nodes/zhangjiajie/1.jpg,/images/nodes/zhangjiajie/3.jpg,/images/nodes/zhangjiajie/4.jpg,/images/nodes/zhangjiajie/6.jpg,/images/nodes/zhangjiajie/8.jpg' WHERE name='张家界国家森林公园';
UPDATE scenic_spot SET images = '/images/scenic/dali.jpg,/images/nodes/dali/1.jpg,/images/nodes/dali/2.jpg,/images/nodes/dali/3.jpg,/images/nodes/dali/6.jpg,/images/nodes/dali/8.jpg' WHERE name='大理古城';