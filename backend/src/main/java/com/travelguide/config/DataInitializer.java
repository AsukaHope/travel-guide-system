package com.travelguide.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travelguide.entity.BrowseRecord;
import com.travelguide.entity.Comment;
import com.travelguide.entity.Favorite;
import com.travelguide.entity.Guide;
import com.travelguide.entity.GuideTag;
import com.travelguide.entity.RouteNode;
import com.travelguide.entity.ScenicSpot;
import com.travelguide.entity.Tag;
import com.travelguide.entity.User;
import com.travelguide.mapper.BrowseRecordMapper;
import com.travelguide.mapper.CommentMapper;
import com.travelguide.mapper.FavoriteMapper;
import com.travelguide.mapper.GuideMapper;
import com.travelguide.mapper.GuideTagMapper;
import com.travelguide.mapper.RouteNodeMapper;
import com.travelguide.mapper.ScenicSpotMapper;
import com.travelguide.mapper.TagMapper;
import com.travelguide.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 启动时初始化默认账号、示例攻略与演示用的行为数据（幂等）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.init-data", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final GuideMapper guideMapper;
    private final GuideTagMapper guideTagMapper;
    private final RouteNodeMapper routeNodeMapper;
    private final ScenicSpotMapper scenicSpotMapper;
    private final TagMapper tagMapper;
    private final FavoriteMapper favoriteMapper;
    private final BrowseRecordMapper browseRecordMapper;
    private final CommentMapper commentMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        User admin = ensureUser("admin", "admin123", "系统管理员", "ADMIN");
        User demo = ensureUser("demo", "123456", "旅行达人", "USER");

        if (guideMapper.selectCount(null) == 0) {
            if (scenicSpotMapper.selectCount(null) == 0) {
                log.warn("未检测到景区基础数据，跳过示例攻略初始化，请先执行 sql/data.sql");
            } else {
                seedGuides(demo);
                log.info("示例攻略数据初始化完成");
            }
        }
        if (favoriteMapper.selectCount(null) == 0 && browseRecordMapper.selectCount(null) == 0) {
            seedDemoBehaviors(demo);
        }
        recomputeCounters();
        log.info("数据初始化完成。默认账号：admin/admin123（管理员）、demo/123456（演示用户）");
    }

    private User ensureUser(String username, String rawPassword, String nickname, String role) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user != null) {
            return user;
        }
        user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(nickname);
        user.setRole(role);
        user.setStatus(1);
        userMapper.insert(user);
        log.info("已创建默认账号：{}（{}）", username, role);
        return user;
    }

    private void seedGuides(User author) {
        Map<String, Tag> tags = tagMapper.selectList(null).stream()
                .collect(Collectors.toMap(Tag::getName, t -> t, (a, b) -> a));
        Map<String, ScenicSpot> spots = scenicSpotMapper.selectList(null).stream()
                .collect(Collectors.toMap(ScenicSpot::getName, s -> s, (a, b) -> a));

        createGuide(author, "杭州西湖两日慢游：春赏苏堤、夜游湖滨", "杭州", "西湖风景名胜区",
                2, "SPRING", "COMFORT", 800, 1500, "COUPLE", "WEEKEND", 1280,
                "周末两天用脚步丈量西湖：第一天苏堤—雷峰塔—河坊街，第二天灵隐寺—龙井村—湖滨步行街，节奏松弛，适合情侣与第一次来杭州的朋友。",
                "<p>西湖的美在于四季与晨昏。这份两天一夜的路线把经典十景与市井烟火结合起来，不赶路、不打卡式奔波。</p>"
                        + "<h3>行程安排</h3><p><strong>Day 1</strong>：断桥残雪 → 白堤 → 苏堤春晓 → 雷峰塔 → 河坊街夜市</p>"
                        + "<p><strong>Day 2</strong>：灵隐寺 → 龙井村 → 湖滨步行街</p>"
                        + "<h3>花费参考</h3><p>人均 800-1500 元（不含往返大交通），住宿推荐湖滨或龙翔桥地铁站附近。</p>",
                List.of("自然风光", "摄影打卡", "休闲度假"),
                List.of(
                        node(1, "断桥残雪", "西湖十景之一，清晨人少适合拍照。", "1小时", 0, "建议 7:30 前到达"),
                        node(2, "苏堤春晓", "沿苏堤步行约 2.8 公里，春天桃红柳绿。", "2小时", 0, "可租共享单车"),
                        node(3, "雷峰塔", "登塔俯瞰西湖全景，傍晚可看夕阳。", "1.5小时", 40, "旺季需提前预约"),
                        node(4, "河坊街", "南宋御街旁的美食街，晚上很热闹。", "2小时", 80, "尝一尝定胜糕和葱包桧")
                ), tags, spots);

        createGuide(author, "北京故宫深度一日游攻略", "北京", "故宫博物院",
                1, "ALL", "ECONOMY", 200, 500, "FAMILY", "ONE_DAY", 960,
                "一条不走回头路的故宫精华路线：午门入、神武门出，覆盖中轴线三大殿与珍宝馆，附预约与避峰提示。",
                "<p>故宫必须提前实名预约。推荐从午门进入，沿中轴线参观太和殿、中和殿、保和殿，再转东西六宫。</p>"
                        + "<h3>路线</h3><p>午门 → 太和殿 → 中和殿 → 保和殿 → 乾清宫 → 珍宝馆 → 御花园 → 神武门</p>"
                        + "<h3>提示</h3><ul><li>建议 8:30 开门即入，预留 3-4 小时</li><li>周一闭馆，节假日票源紧张</li></ul>",
                List.of("人文历史", "摄影打卡"),
                List.of(
                        node(1, "午门", "故宫正门，也是参观入口。", "0.5小时", 60, "门票旺季 60 元，需提前预约"),
                        node(2, "太和殿", "紫禁城最宏伟的宫殿，感受皇家气派。", "1小时", 0, "人流大，注意看管随身物品"),
                        node(3, "珍宝馆", "展出清代宫廷珍宝，值得细看。", "1小时", 10, "需另购门票"),
                        node(4, "神武门", "故宫出口，可登景山公园俯瞰全景。", "0.5小时", 2, "出宫后可去景山万春亭")
                ), tags, spots);

        createGuide(author, "九寨沟秋季彩林徒步三日", "阿坝", "九寨沟风景名胜区",
                3, "AUTUMN", "COMFORT", 1500, 2500, "FRIENDS", "LONG_HOLIDAY", 840,
                "秋天是九寨沟最美的季节。三天两晚的路线覆盖五花海、镜海、诺日朗瀑布与长海，附高原出行注意事项。",
                "<p>九寨沟以翠海、叠瀑、彩林、雪峰、藏情“五绝”著称，秋季彩林层次最丰富。</p>"
                        + "<h3>三日安排</h3><p><strong>Day 1</strong>：抵达沟口，适应海拔，休整。</p>"
                        + "<p><strong>Day 2</strong>：日则沟（五花海、镜海）→ 诺日朗瀑布。</p>"
                        + "<p><strong>Day 3</strong>：则查洼沟（长海、五彩池）→ 返程。</p>"
                        + "<p>高原地区注意防晒与保暖，避免剧烈运动。</p>",
                List.of("自然风光", "摄影打卡", "徒步探险"),
                List.of(
                        node(1, "五花海", "九寨精华，湖水在阳光下呈现多种蓝绿色。", "1.5小时", 0, "上午光线最好"),
                        node(2, "诺日朗瀑布", "中国最宽的钙华瀑布之一。", "1小时", 0, "水雾较大注意相机防水"),
                        node(3, "长海", "九寨沟海拔最高、面积最大的海子。", "1小时", 0, "风大注意保暖"),
                        node(4, "五彩池", "小巧却色彩浓烈的钙华池。", "0.5小时", 0, "从长海步行可达")
                ), tags, spots);

        createGuide(author, "厦门鼓浪屿周末文艺漫步", "厦门", "鼓浪屿",
                2, "ALL", "COMFORT", 600, 1200, "COUPLE", "WEEKEND", 760,
                "两天一夜的鼓浪屿慢节奏路线：菽庄花园、日光岩、龙头路美食与老别墅街区，适合情侣和闺蜜周末出游。",
                "<p>鼓浪屿适合放慢脚步。岛上没有机动车，靠步行丈量老别墅与琴声。</p>"
                        + "<h3>路线建议</h3><p>Day 1：轮渡上岛 → 龙头路 → 菽庄花园 → 港仔后海滨浴场</p>"
                        + "<p>Day 2：日光岩 → 笔山路老别墅 → 返程</p>"
                        + "<p>轮渡往返 35 元，需提前网上购票。</p>",
                List.of("人文历史", "摄影打卡", "美食探店", "休闲度假"),
                List.of(
                        node(1, "龙头路", "岛上最热闹的商业美食街。", "2小时", 100, "沙茶面、土笋冻、叶氏麻糍"),
                        node(2, "菽庄花园", "面朝大海的私家园林，藏海观潮。", "1.5小时", 30, "园内钢琴博物馆值得一看"),
                        node(3, "日光岩", "鼓浪屿最高点，俯瞰全岛与厦门湾。", "1.5小时", 50, "清晨人少视野好")
                ), tags, spots);

        createGuide(author, "黄山两日登顶看云海日出", "黄山", "黄山风景区",
                2, "SPRING", "COMFORT", 1000, 1800, "FRIENDS", "WEEKEND", 690,
                "经典黄山两日线路：云谷索道上、光明顶住宿、次日看日出，再从前山迎客松方向下山。",
                "<p>黄山以奇松、怪石、云海、温泉、冬雪“五绝”闻名，是摄影爱好者的天堂。</p>"
                        + "<h3>路线</h3><p><strong>Day 1</strong>：云谷索道 → 始信峰 → 西海大峡谷 → 光明顶看日落</p>"
                        + "<p><strong>Day 2</strong>：光明顶日出 → 鳌鱼峰 → 迎客松 → 玉屏索道下山</p>"
                        + "<p>山顶住宿紧张，建议提前预订。</p>",
                List.of("自然风光", "摄影打卡", "徒步探险"),
                List.of(
                        node(1, "始信峰", "黄山松景荟萃之地。", "1小时", 0, "索道上站步行可达"),
                        node(2, "西海大峡谷", "黄山最精华的峡谷景观。", "2小时", 0, "台阶多，穿防滑鞋"),
                        node(3, "光明顶", "看日落与日出的绝佳位置。", "2小时", 0, "山顶气温低，带厚外套"),
                        node(4, "迎客松", "黄山的标志性景观。", "1小时", 0, "下山前最后打卡点")
                ), tags, spots);

        createGuide(author, "三亚亲子度假五日慢享阳光沙滩", "三亚", "三亚亚龙湾",
                5, "WINTER", "LUXURY", 4000, 8000, "FAMILY", "LONG_HOLIDAY", 620,
                "五天四晚的亲子度假方案：亚龙湾沙滩、亚特兰蒂斯水世界、热带天堂森林公园，节奏轻松，带娃也不累。",
                "<p>三亚适合冬天带娃避寒。选一家带儿童设施的海景酒店，行程不必排太满。</p>"
                        + "<h3>行程</h3><p>Day 1 抵达亚龙湾休整；Day 2 沙滩+酒店亲子活动；</p>"
                        + "<p>Day 3 亚特兰蒂斯水世界；Day 4 热带天堂森林公园；Day 5 返程。</p>"
                        + "<p>注意防晒防暑，出发前关注台风预报。</p>",
                List.of("亲子游玩", "休闲度假", "摄影打卡"),
                List.of(
                        node(1, "亚龙湾沙滩", "沙质细腻、海水清澈的天然海湾。", "3小时", 0, "海边注意防晒"),
                        node(2, "亚特兰蒂斯水世界", "孩子超爱的水上乐园。", "4小时", 300, "建议自带泳衣"),
                        node(3, "热带天堂森林公园", "热带雨林步道与过江龙索桥。", "3小时", 130, "穿运动鞋，备驱蚊液")
                ), tags, spots);

        createGuide(author, "张家界三日徒步探险路线", "张家界", "张家界国家森林公园",
                3, "AUTUMN", "ECONOMY", 800, 1500, "FRIENDS", "LONG_HOLIDAY", 580,
                "三天两晚覆盖金鞭溪、袁家界、天子山的经典徒步路线，附门票与交通省钱攻略。",
                "<p>张家界国家森林公园是中国第一个国家森林公园，石英砂岩峰林地貌震撼人心。</p>"
                        + "<h3>路线</h3><p><strong>Day 1</strong>：金鞭溪徒步 → 水绕四门</p>"
                        + "<p><strong>Day 2</strong>：袁家界 → 天下第一桥 → 迷魂台</p>"
                        + "<p><strong>Day 3</strong>：天子山 → 十里画廊</p>"
                        + "<p>门票四天有效，建议穿防滑徒步鞋。</p>",
                List.of("自然风光", "摄影打卡", "徒步探险"),
                List.of(
                        node(1, "金鞭溪", "全程约 7.5 公里的溪谷徒步路线。", "3小时", 0, "溪边凉爽，适合夏天"),
                        node(2, "袁家界", "《阿凡达》悬浮山取景灵感地。", "3小时", 0, "张家界地貌精华"),
                        node(3, "天子山", "视野开阔的峰林观景台。", "2小时", 0, "可乘索道上下"),
                        node(4, "十里画廊", "峰林与田园交织的风景线。", "1.5小时", 0, "可乘小火车代步")
                ), tags, spots);

        createGuide(author, "大理环洱海四日慢生活", "大理", "大理古城",
                4, "SPRING", "COMFORT", 1500, 2500, "COUPLE", "LONG_HOLIDAY", 540,
                "四天三晚的大理慢生活：大理古城、环洱海骑行、喜洲古镇与双廊日落，白族风情与苍山洱海一步到位。",
                "<p>大理的魅力在于慢。这份路线把古城、洱海和周边古镇串起来，适合情侣和文艺青年。</p>"
                        + "<h3>行程</h3><p>Day 1 大理古城；Day 2 环洱海西线骑行；</p>"
                        + "<p>Day 3 喜洲古镇+双廊看日落；Day 4 自由活动后返程。</p>"
                        + "<p>紫外线强，注意防晒；环洱海可租电动车。</p>",
                List.of("人文历史", "摄影打卡", "休闲度假", "美食探店"),
                List.of(
                        node(1, "大理古城", "千年古城，人民路与洋人街适合慢慢逛。", "3小时", 0, "烤乳扇、鲜花饼值得尝"),
                        node(2, "喜洲古镇", "白族民居建筑群与稻田风光。", "2.5小时", 30, "尝尝喜洲破酥粑粑"),
                        node(3, "双廊古镇", "洱海东岸的观景小镇，日落绝美。", "2小时", 0, "日落前 1 小时到")
                ), tags, spots);
    }

    private void createGuide(User author, String title, String destination, String scenicName,
                             int days, String season, String budgetLevel, int budgetMin, int budgetMax,
                             String travelType, String timeType, int views,
                             String summary, String content, List<String> tagNames,
                             List<RouteNode> nodes, Map<String, Tag> tags, Map<String, ScenicSpot> spots) {
        Guide guide = new Guide();
        guide.setUserId(author.getId());
        guide.setTitle(title);
        guide.setDestination(destination);
        ScenicSpot spot = scenicName == null ? null : spots.get(scenicName);
        guide.setScenicSpotId(spot == null ? null : spot.getId());
        guide.setDays(days);
        guide.setSeason(season);
        guide.setBudgetLevel(budgetLevel);
        guide.setBudgetMin(budgetMin);
        guide.setBudgetMax(budgetMax);
        guide.setTravelType(travelType);
        guide.setTimeType(timeType);
        guide.setSummary(summary);
        guide.setContent(content);
        guide.setViews(views);
        guide.setFavoriteCount(0);
        guide.setCommentCount(0);
        guide.setStatus("PUBLISHED");
        guideMapper.insert(guide);

        for (String tagName : tagNames) {
            Tag tag = tags.get(tagName);
            if (tag != null) {
                GuideTag relation = new GuideTag();
                relation.setGuideId(guide.getId());
                relation.setTagId(tag.getId());
                guideTagMapper.insert(relation);
            }
        }
        for (RouteNode node : nodes) {
            node.setGuideId(guide.getId());
            routeNodeMapper.insert(node);
        }
    }

    private RouteNode node(int seq, String name, String description, String duration, int cost, String tips) {
        RouteNode node = new RouteNode();
        node.setSeq(seq);
        node.setName(name);
        node.setDescription(description);
        node.setDuration(duration);
        node.setCost(cost);
        node.setTips(tips);
        return node;
    }

    /**
     * 为 demo 用户预置少量行为数据，便于展示个性化推荐效果。
     */
    private void seedDemoBehaviors(User demo) {
        List<Guide> guides = guideMapper.selectList(
                new LambdaQueryWrapper<Guide>().orderByAsc(Guide::getId));
        if (guides.size() < 4) {
            return;
        }
        Guide first = guides.get(0);
        Guide third = guides.get(2);
        Guide fourth = guides.get(3);

        Favorite favorite = new Favorite();
        favorite.setUserId(demo.getId());
        favorite.setGuideId(first.getId());
        favoriteMapper.insert(favorite);

        BrowseRecord fullRead = new BrowseRecord();
        fullRead.setUserId(demo.getId());
        fullRead.setGuideId(third.getId());
        fullRead.setDuration(240);
        fullRead.setIsFullRead(1);
        browseRecordMapper.insert(fullRead);

        Comment comment = new Comment();
        comment.setUserId(demo.getId());
        comment.setGuideId(fourth.getId());
        comment.setContent("写得很详细，周末正准备去，收藏了！");
        comment.setStatus(1);
        commentMapper.insert(comment);
    }

    private void recomputeCounters() {
        List<Guide> all = guideMapper.selectList(null);
        for (Guide guide : all) {
            long favorites = favoriteMapper.selectCount(
                    new LambdaQueryWrapper<Favorite>().eq(Favorite::getGuideId, guide.getId()));
            long comments = commentMapper.selectCount(
                    new LambdaQueryWrapper<Comment>().eq(Comment::getGuideId, guide.getId())
                            .eq(Comment::getStatus, 1));
            guide.setFavoriteCount((int) favorites);
            guide.setCommentCount((int) comments);
            guideMapper.updateById(guide);
        }
    }
}
