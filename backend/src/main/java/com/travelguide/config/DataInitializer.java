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
 * 启动时初始化默认账号、示例攻略（含详细路线与封面图）与演示用的行为数据（幂等）。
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

    /**
     * 行程时间节点：key = 攻略 slug-节点序号，value = { 第几天, 开始时间 HH:mm }
     */
    private static final Map<String, String[]> NODE_TIMES = Map.ofEntries(
            Map.entry("xihu-1", new String[]{"1", "07:30"}),
            Map.entry("xihu-2", new String[]{"1", "08:30"}),
            Map.entry("xihu-3", new String[]{"1", "09:40"}),
            Map.entry("xihu-4", new String[]{"1", "11:30"}),
            Map.entry("xihu-5", new String[]{"1", "13:30"}),
            Map.entry("xihu-6", new String[]{"1", "16:00"}),
            Map.entry("xihu-7", new String[]{"1", "18:30"}),
            Map.entry("xihu-8", new String[]{"2", "07:00"}),
            Map.entry("xihu-9", new String[]{"2", "10:00"}),
            Map.entry("xihu-10", new String[]{"2", "13:00"}),
            Map.entry("xihu-11", new String[]{"2", "17:30"}),
            Map.entry("xihu-12", new String[]{"2", "19:30"}),
            Map.entry("gugong-1", new String[]{"1", "08:30"}),
            Map.entry("gugong-2", new String[]{"1", "09:00"}),
            Map.entry("gugong-3", new String[]{"1", "10:00"}),
            Map.entry("gugong-4", new String[]{"1", "10:40"}),
            Map.entry("gugong-5", new String[]{"1", "11:40"}),
            Map.entry("gugong-6", new String[]{"1", "12:20"}),
            Map.entry("gugong-7", new String[]{"1", "13:00"}),
            Map.entry("gugong-8", new String[]{"1", "13:30"}),
            Map.entry("gugong-9", new String[]{"1", "13:50"}),
            Map.entry("gugong-10", new String[]{"1", "15:30"}),
            Map.entry("jiuzhaigou-1", new String[]{"1", "15:00"}),
            Map.entry("jiuzhaigou-2", new String[]{"2", "09:00"}),
            Map.entry("jiuzhaigou-3", new String[]{"2", "10:30"}),
            Map.entry("jiuzhaigou-4", new String[]{"2", "07:30"}),
            Map.entry("jiuzhaigou-5", new String[]{"2", "12:00"}),
            Map.entry("jiuzhaigou-6", new String[]{"2", "13:30"}),
            Map.entry("jiuzhaigou-7", new String[]{"2", "14:40"}),
            Map.entry("jiuzhaigou-8", new String[]{"3", "09:00"}),
            Map.entry("jiuzhaigou-9", new String[]{"3", "11:00"}),
            Map.entry("jiuzhaigou-10", new String[]{"3", "17:00"}),
            Map.entry("gulangyu-1", new String[]{"1", "09:00"}),
            Map.entry("gulangyu-2", new String[]{"1", "10:00"}),
            Map.entry("gulangyu-3", new String[]{"1", "13:00"}),
            Map.entry("gulangyu-4", new String[]{"1", "15:30"}),
            Map.entry("gulangyu-5", new String[]{"2", "07:30"}),
            Map.entry("gulangyu-6", new String[]{"2", "09:30"}),
            Map.entry("gulangyu-7", new String[]{"2", "11:00"}),
            Map.entry("gulangyu-8", new String[]{"2", "13:00"}),
            Map.entry("gulangyu-9", new String[]{"2", "15:00"}),
            Map.entry("huangshan-1", new String[]{"1", "07:00"}),
            Map.entry("huangshan-2", new String[]{"1", "08:30"}),
            Map.entry("huangshan-3", new String[]{"1", "10:00"}),
            Map.entry("huangshan-4", new String[]{"1", "11:30"}),
            Map.entry("huangshan-5", new String[]{"1", "16:30"}),
            Map.entry("huangshan-6", new String[]{"1", "18:00"}),
            Map.entry("huangshan-7", new String[]{"2", "05:00"}),
            Map.entry("huangshan-8", new String[]{"2", "07:30"}),
            Map.entry("huangshan-9", new String[]{"2", "09:30"}),
            Map.entry("huangshan-10", new String[]{"2", "11:00"}),
            Map.entry("sanya-1", new String[]{"1", "14:00"}),
            Map.entry("sanya-2", new String[]{"2", "09:00"}),
            Map.entry("sanya-3", new String[]{"2", "13:30"}),
            Map.entry("sanya-4", new String[]{"2", "16:30"}),
            Map.entry("sanya-5", new String[]{"3", "09:00"}),
            Map.entry("sanya-6", new String[]{"3", "15:00"}),
            Map.entry("sanya-7", new String[]{"4", "08:30"}),
            Map.entry("sanya-8", new String[]{"5", "17:30"}),
            Map.entry("sanya-9", new String[]{"5", "19:00"}),
            Map.entry("sanya-10", new String[]{"5", "21:00"}),
            Map.entry("zhangjiajie-1", new String[]{"1", "08:00"}),
            Map.entry("zhangjiajie-2", new String[]{"1", "11:30"}),
            Map.entry("zhangjiajie-3", new String[]{"1", "13:00"}),
            Map.entry("zhangjiajie-4", new String[]{"2", "09:00"}),
            Map.entry("zhangjiajie-5", new String[]{"2", "13:00"}),
            Map.entry("zhangjiajie-6", new String[]{"3", "08:30"}),
            Map.entry("zhangjiajie-7", new String[]{"3", "11:00"}),
            Map.entry("zhangjiajie-8", new String[]{"3", "14:00"}),
            Map.entry("zhangjiajie-9", new String[]{"3", "18:00"}),
            Map.entry("dali-1", new String[]{"1", "15:00"}),
            Map.entry("dali-2", new String[]{"2", "09:00"}),
            Map.entry("dali-3", new String[]{"2", "11:00"}),
            Map.entry("dali-4", new String[]{"2", "14:30"}),
            Map.entry("dali-5", new String[]{"2", "16:30"}),
            Map.entry("dali-6", new String[]{"3", "14:00"}),
            Map.entry("dali-7", new String[]{"3", "09:30"}),
            Map.entry("dali-8", new String[]{"4", "07:00"}),
            Map.entry("dali-9", new String[]{"4", "09:00"}),
            Map.entry("dali-10", new String[]{"4", "14:00"})
    );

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
                log.info("示例攻略数据初始化完成（含详细路线与封面图）");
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

        // ============================ 1. 杭州西湖 ============================
        createGuide(author, "杭州西湖两日慢游：春赏苏堤、夜游湖滨", "杭州", "西湖风景名胜区",
                "/images/guide/xihu.jpg", 2, "SPRING", "COMFORT", 800, 1500, "COUPLE", "WEEKEND", 1280,
                "周末两天用脚步丈量西湖：Day1 断桥—白堤—孤山—苏堤—雷峰塔—河坊街，Day2 灵隐寺—龙井村—九溪—湖滨步行街，附交通、住宿、预算与避坑提示。",
                """
                <p>西湖的美在于四季与晨昏。这份两天一夜的路线把经典十景与市井烟火结合起来，不赶路、不打卡式奔波，适合情侣与第一次来杭州的朋友。</p>
                <h3>Day 1 · 湖西经典线</h3>
                <ul>
                  <li><strong>07:30 断桥残雪</strong>：清晨人少，拍西湖晨雾与断桥倒影。</li>
                  <li><strong>08:30 白堤 → 平湖秋月 → 孤山</strong>：沿湖慢走约 1.5 公里，可顺路逛浙江省博物馆（免费，周一闭馆）。</li>
                  <li><strong>11:30 楼外楼（孤山店）</strong>：西湖醋鱼、东坡肉、龙井虾仁，人均约 120 元。</li>
                  <li><strong>13:30 苏堤春晓</strong>：苏堤全长约 2.8 公里，步行 1.5~2 小时，春天桃红柳绿。</li>
                  <li><strong>16:00 雷峰塔</strong>：登塔俯瞰西湖全景与夕照，门票 40 元。</li>
                  <li><strong>18:30 河坊街 / 南宋御街</strong>：定胜糕、葱包桧、片儿川，晚上很热闹。</li>
                </ul>
                <h3>Day 2 · 禅意茶香线</h3>
                <ul>
                  <li><strong>07:00 灵隐寺 · 飞来峰</strong>：千年古刹与石窟造像，门票合计约 75 元，早到避人流。</li>
                  <li><strong>10:00 龙井村</strong>：茶园漫步、品一杯龙井，看茶农炒茶。</li>
                  <li><strong>13:00 九溪十八涧</strong>：沿溪徒步约 2 小时，溪水、茶园、古道相映。</li>
                  <li><strong>17:30 湖滨步行街</strong>：逛街吃饭，看西湖音乐喷泉（场次以官方公告为准）。</li>
                </ul>
                <h3>交通与住宿</h3>
                <p>地铁 1 号线龙翔桥站步行约 10 分钟到西湖；杭州东站乘地铁约 25 分钟。住宿推荐湖滨或龙翔桥地铁站附近。</p>
                <h3>花费参考</h3>
                <p>人均 800~1500 元（不含往返大交通）：门票约 115 元，餐饮约 200~300 元/天，湖景酒店 400~800 元/晚。</p>
                <h3>避坑提示</h3>
                <ul>
                  <li>节假日西湖景区部分道路限行，自驾请提前查询限行规定。</li>
                  <li>灵隐寺外“看相/请香”推销较多，不要轻信。</li>
                  <li>游船请认准官方码头，不要搭乘无证私船。</li>
                </ul>
                """,
                List.of("自然风光", "摄影打卡", "休闲度假"),
                List.of(
                        node(1, "断桥残雪", "白堤起点，西湖十景之一；清晨薄雾中的断桥最出片，可远眺保俶塔。", "1小时", 0, "建议 7:30 前到；地铁 1 号线凤起路站步行约 15 分钟"),
                        node(2, "白堤 · 平湖秋月", "沿白堤步行约 1 公里，经平湖秋月、孤山，一边是外西湖一边是里西湖。", "1小时", 0, "适合慢走拍照，春天桃柳夹岸"),
                        node(3, "浙江省博物馆（孤山馆区）", "免费开放的综合性博物馆，看河姆渡、良渚等浙江历史文物。", "1小时", 0, "周一闭馆，需提前在官方公众号预约"),
                        node(4, "楼外楼（孤山店）", "百年杭帮菜馆，西湖醋鱼、东坡肉、龙井虾仁是招牌。", "1小时", 120, "周末排队久，建议 11:00 前到或提前取号"),
                        node(5, "苏堤春晓", "苏堤全长约 2.8 公里，六桥烟柳，春天桃红柳绿，是骑行与步行的经典路线。", "2小时", 0, "可租共享单车；步行约需 1.5 小时"),
                        node(6, "雷峰塔", "登塔俯瞰西湖全景与夕照，塔内可看遗址与白蛇传故事展。", "1.5小时", 40, "旺季需提前线上购票；塔内电梯排队久"),
                        node(7, "河坊街 · 南宋御街", "晚上逛吃的好去处：定胜糕、葱包桧、片儿川、龙须糖。", "2小时", 80, "周末人多建议错峰；可顺路登吴山城隍阁"),
                        node(8, "灵隐寺 · 飞来峰", "千年古刹与飞来峰石窟造像，是杭州香火最旺的寺院。", "2小时", 75, "7:00 开门，尽量早到；飞来峰 45 元 + 灵隐寺香花券 30 元"),
                        node(9, "龙井村", "西湖龙井原产地，茶园沿山坡铺开，可以品茶、看炒茶。", "1.5小时", 50, "买茶先问价，避免高价“茶农推荐”"),
                        node(10, "九溪十八涧", "从龙井村沿溪而下约 2 小时的徒步线，溪水、茶园、古道相映。", "2小时", 0, "穿舒适鞋子；雨后溪水更美"),
                        node(11, "湖滨步行街 · 音乐喷泉", "西湖边的商业步行街，晚上有音乐喷泉，适合逛街吃饭看夜景。", "1.5小时", 0, "喷泉场次以官方公告为准，周末提前占位"),
                        node(12, "返程", "从湖滨乘地铁 1 号线到杭州东站约 25 分钟，结束两天行程。", "0.5小时", 0, "提前预留 1 小时到站")
                ), tags, spots);

        // ============================ 2. 北京故宫 ============================
        createGuide(author, "北京故宫深度一日游攻略", "北京", "故宫博物院",
                "/images/guide/gugong.jpg", 1, "ALL", "ECONOMY", 200, 500, "FAMILY", "ONE_DAY", 960,
                "一条不走回头路的故宫精华路线：午门入、神武门出，覆盖中轴线三大殿、珍宝馆与钟表馆，再登景山万春亭俯瞰故宫全景，附预约与避峰提示。",
                """
                <p>故宫需提前实名预约，建议从午门进入、沿中轴线参观，再转内廷与东西六宫，最后登景山俯瞰全景。全程约 6 小时、不走回头路。</p>
                <h3>路线总览</h3>
                <p>午门 → 太和殿 → 中和殿 → 保和殿 → 珍宝馆 → 钟表馆 → 乾清宫 → 御花园 → 神武门 → 景山公园</p>
                <h3>时间安排</h3>
                <ul>
                  <li><strong>08:30 午门入宫</strong>：提前 7 天在“故宫博物院”小程序实名预约（旺季 60 元），刷身份证入园。</li>
                  <li><strong>09:00 太和殿</strong>：金銮殿，登基大典举办地。</li>
                  <li><strong>10:00 中和殿 → 保和殿</strong>：看保和殿后的云龙石雕。</li>
                  <li><strong>10:40 珍宝馆（宁寿宫区）</strong>：金瓯永固杯、大禹治水图玉山，另购 10 元门票。</li>
                  <li><strong>11:40 钟表馆（奉先殿）</strong>：中西合璧的古钟表，11:00 / 14:00 有演示。</li>
                  <li><strong>12:20 乾清宫 → 交泰殿 → 坤宁宫</strong>：内廷后三宫。</li>
                  <li><strong>13:00 御花园</strong>：休息、拍照、补给。</li>
                  <li><strong>13:30 神武门出宫 → 景山万春亭</strong>：登高俯瞰故宫全景的最佳机位（门票 2 元）。</li>
                  <li><strong>15:30 什刹海 / 南锣鼓巷</strong>：吃炸酱面、卤煮、涮羊肉。</li>
                </ul>
                <h3>花费参考</h3>
                <p>人均 200~500 元：故宫 60 + 珍宝馆 10 + 钟表馆 10 + 景山 2 + 午餐及小吃约 80~150 元。</p>
                <h3>实用提示</h3>
                <ul>
                  <li>周一闭馆（法定节假日除外），一定提前预约。</li>
                  <li>宫内禁止吸烟，部分展品禁止拍照与使用闪光灯。</li>
                  <li>广场无遮挡，夏天带伞、冬天注意保暖。</li>
                </ul>
                """,
                List.of("人文历史", "摄影打卡"),
                List.of(
                        node(1, "午门（08:30 入宫）", "故宫唯一入口，红墙金瓦的起点。", "0.5小时", 60, "提前 7 天在“故宫博物院”小程序实名预约；带身份证"),
                        node(2, "太和殿", "紫禁城最宏伟的宫殿，俗称金銮殿，登基大典在此举行。", "1小时", 0, "广场无遮挡，夏天带伞"),
                        node(3, "中和殿 · 保和殿", "中轴线三大殿的后两座，保和殿后的大石雕（云龙石雕）值得一看。", "0.5小时", 0, "继续沿中轴线前行"),
                        node(4, "珍宝馆（宁寿宫区）", "展出金瓯永固杯、大禹治水图玉山等宫廷珍宝。", "1小时", 10, "需另购 10 元门票，限流"),
                        node(5, "钟表馆（奉先殿）", "中西合璧的古代钟表馆，整点有演示。", "0.5小时", 10, "11:00 / 14:00 有讲解演示"),
                        node(6, "乾清宫 · 交泰殿 · 坤宁宫", "内廷后三宫，皇帝寝宫与皇后居所。", "0.5小时", 0, "人多，请顺着人流方向参观"),
                        node(7, "御花园", "古树奇石与亭台楼阁，中轴线尽头休息拍照的好地方。", "0.5小时", 0, "可在此补给、休息"),
                        node(8, "神武门出宫", "故宫北门，出宫后正对景山公园南门。", "0.2小时", 0, "神武门只出不进，别走回头路"),
                        node(9, "景山公园 · 万春亭", "登景山最高点俯瞰故宫全景，是拍“紫禁城全景”的最佳机位。", "1小时", 2, "景山门票 2 元；日落前 1 小时光线最美"),
                        node(10, "什刹海 / 南锣鼓巷", "晚上逛老北京胡同，吃炸酱面、卤煮、涮羊肉。", "1.5小时", 60, "从景山步行约 15 分钟到地安门")
                ), tags, spots);

        // ============================ 3. 九寨沟 ============================
        createGuide(author, "九寨沟秋季彩林徒步三日", "阿坝", "九寨沟风景名胜区",
                "/images/guide/jiuzhaigou.jpg", 3, "AUTUMN", "COMFORT", 1500, 2500, "FRIENDS", "LONG_HOLIDAY", 840,
                "三天两晚覆盖日则沟、则查洼沟、树正沟三大主沟：五花海、镜海、诺日朗瀑布、长海、五彩池一个不落，附高原出行注意事项。",
                """
                <p>九寨沟以翠海、叠瀑、彩林、雪峰、藏情“五绝”著称，秋天是色彩最丰富的季节。三天两晚的路线覆盖日则沟、则查洼沟、树正沟三大主沟。</p>
                <h3>Day 1 · 抵达沟口，适应海拔</h3>
                <p>入住沟口酒店（海拔约 2000 米），采购次日干粮与水，早点休息。首日不要剧烈运动，多喝水、不饮酒。</p>
                <h3>Day 2 · 日则沟 + 则查洼沟</h3>
                <ul>
                  <li><strong>07:30 镜海</strong>：无风时湖面如镜，倒影最美。</li>
                  <li><strong>09:00 五花海</strong>：九寨精华，湖水蓝绿相间，上午光线最好。</li>
                  <li><strong>10:30 珍珠滩瀑布</strong>：《西游记》片头取景地，栈道湿滑注意脚下。</li>
                  <li><strong>12:00 诺日朗瀑布 / 午餐</strong>：中国最宽的钙华瀑布之一。</li>
                  <li><strong>13:30 长海 → 五彩池</strong>：海拔最高的海子与色彩最浓的钙华池。</li>
                </ul>
                <h3>Day 3 · 树正沟返程</h3>
                <p>树正群海 → 树正瀑布 → 芦苇海 → 盆景滩，观光车随上随下；下午从沟口返程。</p>
                <h3>花费参考</h3>
                <p>人均 1500~2500 元：门票 169 元 + 观光车 90 元，沟口酒店 300~500 元/晚，餐饮约 100~150 元/天。</p>
                <h3>注意事项</h3>
                <ul>
                  <li>高原地区注意防晒、保暖，避免剧烈运动。</li>
                  <li>景区内禁止吸烟、禁止投喂野生动物。</li>
                  <li>秋季早晚温差大，备一件保暖外套。</li>
                </ul>
                """,
                List.of("自然风光", "摄影打卡", "徒步探险"),
                List.of(
                        node(1, "沟口入住 · 适应海拔", "抵达九寨沟沟口，入住酒店休整；沟口海拔约 2000 米。", "1小时", 0, "首日别剧烈运动，多喝水少饮酒"),
                        node(2, "五花海（Day2 上午）", "九寨精华，湖水在阳光下呈现多种蓝绿色，水中倒木清晰可见。", "1.5小时", 0, "9:00~10:00 光线最佳；走栈道观景"),
                        node(3, "珍珠滩瀑布", "《西游记》片头取景地，水流在钙华滩上溅起珍珠般的水花。", "1小时", 0, "栈道湿滑，穿防滑鞋"),
                        node(4, "镜海", "无风时湖面如镜，倒映雪山森林，是九寨最具代表性的倒影。", "0.5小时", 0, "建议一早先来镜海"),
                        node(5, "诺日朗瀑布 · 午餐", "中国最宽的钙华瀑布之一，宽约 300 米；附近游客中心可用午餐。", "1小时", 50, "水雾较大，注意相机防水"),
                        node(6, "则查洼沟 · 长海", "沟内海拔最高、面积最大的海子，四周雪峰环抱。", "1小时", 0, "风大，带薄外套"),
                        node(7, "五彩池", "小巧却色彩最浓的钙华池，从长海步行约 1 公里可达。", "0.5小时", 0, "下坡栈道注意脚下"),
                        node(8, "树正群海", "由多个大小海子组成的钙华梯湖，树正瀑布就在旁边。", "1小时", 0, "观光车随上随下"),
                        node(9, "芦苇海 · 盆景滩", "返程路上的最后一站，芦苇荡与溪流相映成趣。", "0.5小时", 0, "秋季芦苇金黄非常出片"),
                        node(10, "藏家乐晚餐", "牦牛肉火锅、青稞饼、酥油茶，体验藏族风味。", "1.5小时", 100, "高原地区少吃多餐，避免饮酒")
                ), tags, spots);

        // ============================ 4. 厦门鼓浪屿 ============================
        createGuide(author, "厦门鼓浪屿周末文艺漫步", "厦门", "鼓浪屿",
                "/images/guide/gulangyu.jpg", 2, "ALL", "COMFORT", 600, 1200, "COUPLE", "WEEKEND", 760,
                "两天一夜的鼓浪屿慢节奏路线：菽庄花园、日光岩、龙头路美食与老别墅街区，附轮渡购票、避峰与美食清单。",
                """
                <p>鼓浪屿适合放慢脚步。岛上没有机动车，全靠步行丈量老别墅、琴声与海风，这份两天一夜的路线适合情侣和闺蜜周末出游。</p>
                <h3>Day 1 · 上岛文艺漫步</h3>
                <ul>
                  <li><strong>09:00 厦鼓码头 → 三丘田码头</strong>：提前在“厦门轮渡有限公司”公众号购票，往返 35 元、约 20 分钟。</li>
                  <li><strong>10:00 龙头路美食街</strong>：沙茶面、土笋冻、叶氏麻糍、林氏鱼丸。</li>
                  <li><strong>13:00 菽庄花园</strong>：藏海观潮的私家园林，内有钢琴博物馆（整点有演奏）。</li>
                  <li><strong>15:30 港仔后海滨浴场</strong>：踩沙看海，傍晚等一场日落。</li>
                  <li><strong>18:00 中山路步行街</strong>：轮渡回厦门岛，逛老街吃夜宵。</li>
                </ul>
                <h3>Day 2 · 登高看全岛</h3>
                <ul>
                  <li><strong>07:30 日光岩</strong>：鼓浪屿最高点，俯瞰红瓦屋顶与厦门湾，早去人少。</li>
                  <li><strong>09:30 笔山路老别墅</strong>：百年老宅、红砖拱廊与哥特式教堂。</li>
                  <li><strong>11:00 皓月园</strong>：郑成功雕像矗立海边。</li>
                  <li><strong>13:00 风琴博物馆（八卦楼）</strong>：亚洲最大的管风琴博物馆。</li>
                  <li><strong>15:00 三丘田码头返程</strong>：注意末班船时间。</li>
                </ul>
                <h3>花费参考</h3>
                <p>人均 600~1200 元：轮渡 35 元，核心景点联票约 90~100 元，民宿 300~600 元/晚，餐饮约 150 元/天。</p>
                <h3>避坑提示</h3>
                <ul>
                  <li>岛上部分老宅为私宅，不要擅自进入。</li>
                  <li>海鲜排档先问清单价与加工费。</li>
                  <li>旺季船票紧张，务必提前 1~2 天购票。</li>
                </ul>
                """,
                List.of("人文历史", "摄影打卡", "美食探店", "休闲度假"),
                List.of(
                        node(1, "邮轮中心厦鼓码头 → 轮渡上岛", "提前在“厦门轮渡有限公司”公众号购票，往返 35 元，航程约 20 分钟。", "1小时", 35, "带身份证刷证登船；选三丘田码头更靠近龙头路"),
                        node(2, "龙头路美食街", "沙茶面、土笋冻、叶氏麻糍、林氏鱼丸、海蛎煎都在这里。", "2小时", 100, "避开 12:00~13:30 高峰"),
                        node(3, "菽庄花园", "面朝大海的私家园林，藏海观潮；园内有钢琴博物馆。", "1.5小时", 30, "钢琴博物馆整点有演奏"),
                        node(4, "港仔后海滨浴场", "鼓浪屿最大的沙滩，傍晚看日落很棒。", "1小时", 0, "傍晚拍照光线柔和"),
                        node(5, "日光岩（Day2 清晨）", "鼓浪屿最高点，俯瞰全岛红瓦屋顶与厦门湾。", "1.5小时", 50, "7:30 开门，早去人少不晒"),
                        node(6, "笔山路老别墅", "百年老宅、红砖拱廊与哥特式教堂，文艺拍照胜地。", "1.5小时", 0, "部分为私宅，不要擅自进入"),
                        node(7, "皓月园", "郑成功巨型雕像矗立海边，是眺望厦门岛的好位置。", "0.5小时", 30, "可与日光岩买联票"),
                        node(8, "风琴博物馆（八卦楼）", "亚洲最大的管风琴博物馆，红砖穹顶老建筑。", "1小时", 20, "注意开放时间"),
                        node(9, "三丘田码头返程", "傍晚乘轮渡回厦门岛，可顺路逛中山路步行街。", "1小时", 0, "末班船时间以当日公告为准")
                ), tags, spots);

        // ============================ 5. 黄山 ============================
        createGuide(author, "黄山两日登顶看云海日出", "黄山", "黄山风景区",
                "/images/guide/huangshan.jpg", 2, "SPRING", "COMFORT", 1000, 1800, "FRIENDS", "WEEKEND", 690,
                "经典黄山两日线路：云谷索道上、光明顶住宿、次日看日出，再从前山迎客松方向下山；含索道、住宿、花费与保暖提示。",
                """
                <p>黄山以奇松、怪石、云海、温泉、冬雪“五绝”闻名。经典两日线路：云谷索道上山，光明顶住宿，次日看日出后从前山迎客松方向下山。</p>
                <h3>Day 1 · 后山上山 · 西海大峡谷</h3>
                <ul>
                  <li><strong>07:00 汤口换乘中心 → 云谷寺</strong>：乘景区大巴，再换云谷索道（80 元）上山。</li>
                  <li><strong>08:30 始信峰</strong>：“不到始信峰，不见黄山松”，看黑虎松、连理松。</li>
                  <li><strong>10:00 北海景区</strong>：午餐或补给，山上物价较高可自带干粮。</li>
                  <li><strong>11:30 西海大峡谷</strong>：一环、二环栈道，黄山最精华的峡谷景观。</li>
                  <li><strong>16:30 光明顶</strong>：看日落与云海，海拔 1840 米。</li>
                  <li><strong>18:00 山顶住宿</strong>：光明顶/白云宾馆，提前 1~2 周订房。</li>
                </ul>
                <h3>Day 2 · 看日出 · 前山下山</h3>
                <ul>
                  <li><strong>05:00 光明顶日出</strong>：提前查好日出时间，带手电占机位。</li>
                  <li><strong>07:30 鳌鱼峰 → 一线天</strong>：陡峭但风景绝佳，恐高者量力而行。</li>
                  <li><strong>09:30 迎客松 · 玉屏楼</strong>：与国宝迎客松合影。</li>
                  <li><strong>11:00 玉屏索道下山</strong>：索道 90 元，再换景区大巴回汤口。</li>
                </ul>
                <h3>花费参考</h3>
                <p>人均 1000~1800 元：门票 190 元，云谷索道 80 + 玉屏索道 90，山顶住宿 600~1200 元/晚，餐饮约 100 元/天。</p>
                <h3>注意事项</h3>
                <ul>
                  <li>山顶气温低、风大，夏季也需要外套。</li>
                  <li>台阶多且陡，穿防滑运动鞋；膝盖不好可乘观光缆车。</li>
                  <li>索道受天气影响可能停运，出发前关注景区公告。</li>
                </ul>
                """,
                List.of("自然风光", "摄影打卡", "徒步探险"),
                List.of(
                        node(1, "汤口换乘中心 → 云谷寺", "在汤口换乘景区大巴到云谷寺，乘云谷索道上山（旺季 80 元）。", "1小时", 80, "旺季排队久，建议 7:00 前到换乘中心"),
                        node(2, "始信峰", "“不到始信峰，不见黄山松”，黑虎松、连理松都在附近。", "1小时", 0, "索道上站步行约 15 分钟"),
                        node(3, "北海景区 · 午餐", "北海宾馆附近补给，山上物价较高，可自带一些干粮。", "1小时", 80, "山上矿泉水约 10 元/瓶"),
                        node(4, "西海大峡谷", "黄山最精华的峡谷景观，一环、二环栈道，云雾缭绕。", "2.5小时", 0, "台阶多，膝盖不好可乘观光缆车"),
                        node(5, "光明顶", "黄山第二高峰，看日落与云海的绝佳位置。", "2小时", 0, "山顶气温低，备冲锋衣/羽绒服"),
                        node(6, "山顶住宿（光明顶/白云宾馆）", "提前订房，住山上方便次日看日出。", "0.5小时", 600, "旺季一房难求，至少提前 1~2 周预订"),
                        node(7, "光明顶日出（Day2 05:00）", "凌晨起床占位，看红日从云海升起。", "1小时", 0, "查好当日日出时间，带手电"),
                        node(8, "鳌鱼峰 → 一线天", "从天海经鳌鱼峰、一线天下到莲花亭，陡峭但风景绝佳。", "1小时", 0, "恐高者量力而行"),
                        node(9, "迎客松 · 玉屏楼", "与国宝迎客松合影，玉屏楼前看天都峰、莲花峰。", "1小时", 0, "拍照排队，注意安全"),
                        node(10, "玉屏索道下山", "乘玉屏索道下山（90 元），再换景区大巴回汤口。", "1小时", 90, "旺季索道排队约 30~60 分钟")
                ), tags, spots);

        // ============================ 6. 三亚 ============================
        createGuide(author, "三亚亲子度假五日慢享阳光沙滩", "三亚", "三亚亚龙湾",
                "/images/guide/sanya.jpg", 5, "WINTER", "LUXURY", 4000, 8000, "FAMILY", "LONG_HOLIDAY", 620,
                "五天四晚亲子度假方案：亚龙湾沙滩、亚特兰蒂斯水世界、热带天堂森林公园、蜈支洲岛，节奏轻松、带娃不累，附防晒与花费参考。",
                """
                <p>三亚适合冬天带娃避寒。五天四晚的亲子度假方案：亚龙湾沙滩、亚特兰蒂斯水世界、热带天堂森林公园与蜈支洲岛，节奏轻松，带娃也不累。</p>
                <h3>Day 1 · 抵达三亚</h3>
                <p>凤凰机场 → 亚龙湾酒店（打车约 40 分钟），入住海景亲子酒店，休整。</p>
                <h3>Day 2 · 亚龙湾沙滩 + 热带天堂森林公园</h3>
                <ul>
                  <li><strong>09:00 亚龙湾沙滩</strong>：沙质细腻、海水清澈，玩沙、游泳。</li>
                  <li><strong>13:30 亚龙湾热带天堂森林公园</strong>：过江龙索桥、鸟巢度假村、《非诚勿扰2》取景地。</li>
                  <li><strong>17:30 酒店泳池 / 海边看日落</strong>。</li>
                </ul>
                <h3>Day 3 · 亚特兰蒂斯水世界</h3>
                <p>全天泡水世界：鲨鱼穿越、放手一搏等滑道；傍晚逛失落的空间水族馆。</p>
                <h3>Day 4 · 蜈支洲岛</h3>
                <p>乘船登岛：潜水和浮潜、环岛电瓶车、海滨浴场，海水能见度很高。</p>
                <h3>Day 5 · 椰梦长廊 + 返程</h3>
                <p>三亚湾椰梦长廊看日落，晚上第一市场吃海鲜；次日返程。</p>
                <h3>花费参考</h3>
                <p>人均 4000~8000 元：往返机票另计，酒店 600~1500 元/晚，亚特兰蒂斯水世界约 300 元/人，蜈支洲岛约 500 元/人（含船票、上岛费）。</p>
                <h3>注意事项</h3>
                <ul>
                  <li>紫外线极强，SPF50+ 防晒霜每 2 小时补涂一次。</li>
                  <li>6~10 月为台风季，出发前关注天气。</li>
                  <li>海上项目选择正规运营商家，提前问清价格。</li>
                </ul>
                """,
                List.of("亲子游玩", "休闲度假", "摄影打卡"),
                List.of(
                        node(1, "凤凰机场 → 亚龙湾酒店（Day1）", "抵达三亚凤凰机场，打车或酒店接机到亚龙湾，约 40 分钟。", "1.5小时", 60, "机场打车约 40~80 元；提前确认酒店接机"),
                        node(2, "亚龙湾沙滩（Day2）", "沙质细腻、海水清澈的“天下第一湾”，适合玩沙、游泳。", "3小时", 0, "SPF50+ 防晒霜每 2 小时补涂一次"),
                        node(3, "亚龙湾热带天堂森林公园", "过江龙索桥、《非诚勿扰2》试婚房取景地、鸟巢度假村。", "3小时", 130, "带驱蚊液，穿运动鞋"),
                        node(4, "亚龙湾海底世界 / 帆船出海", "可选体验潜水、帆船、摩托艇等海上项目。", "2小时", 300, "选正规运营商家，提前问清价格"),
                        node(5, "亚特兰蒂斯水世界（Day3）", "大型水上乐园，滑道与“放手一搏”等刺激项目。", "4小时", 300, "提前网上购票，带泳衣和防水袋"),
                        node(6, "失落的空间水族馆", "亚特兰蒂斯内的水族馆，看白鲸、鲨鱼与美人鱼表演。", "1.5小时", 150, "与门票联票更划算"),
                        node(7, "蜈支洲岛（Day4）", "潜水、海钓、环岛电瓶车，海水能见度很高。", "6小时", 500, "船票 + 上岛费约 144 元，提前购票；晕船者备药"),
                        node(8, "椰梦长廊看日落", "三亚湾海滨大道，20 公里椰林与海岸线。", "1.5小时", 0, "日落约 18:30，提前看天气"),
                        node(9, "第一市场海鲜大餐", "买海鲜找加工店现做，和乐蟹、芒果螺、基围虾。", "1.5小时", 200, "先问清加工费，选择正规加工店"),
                        node(10, "返程", "酒店退房前往凤凰机场，结束五天行程。", "1小时", 0, "国内航班提前 2 小时到机场")
                ), tags, spots);

        // ============================ 7. 张家界 ============================
        createGuide(author, "张家界三日徒步探险路线", "张家界", "张家界国家森林公园",
                "/images/guide/zhangjiajie.jpg", 3, "AUTUMN", "ECONOMY", 800, 1500, "FRIENDS", "LONG_HOLIDAY", 580,
                "三天两晚覆盖金鞭溪、袁家界、天子山、十里画廊、黄石寨的经典徒步路线，附门票、百龙天梯与交通省钱攻略。",
                """
                <p>张家界国家森林公园是中国第一个国家森林公园，石英砂岩峰林地貌震撼人心。三天两晚的路线覆盖金鞭溪、袁家界、天子山、十里画廊等精华景点。</p>
                <h3>Day 1 · 金鞭溪 → 袁家界</h3>
                <ul>
                  <li><strong>08:00 森林公园门票站 → 金鞭溪</strong>：沿溪徒步约 7.5 公里，看金鞭岩、水绕四门。</li>
                  <li><strong>11:30 水绕四门 → 百龙天梯</strong>：乘世界最高户外电梯上袁家界（72 元）。</li>
                  <li><strong>13:00 袁家界</strong>：迷魂台、天下第一桥，《阿凡达》悬浮山原型。</li>
                </ul>
                <h3>Day 2 · 天子山 + 杨家界</h3>
                <ul>
                  <li><strong>09:00 天子山</strong>：贺龙公园、御笔峰、仙女散花。</li>
                  <li><strong>13:00 杨家界 · 乌龙寨</strong>：险峻山寨与天然峰墙。</li>
                  <li><strong>17:00 环保车返回客栈</strong>。</li>
                </ul>
                <h3>Day 3 · 十里画廊 + 黄石寨</h3>
                <ul>
                  <li><strong>08:30 十里画廊</strong>：三姊妹峰、采药老人，可乘观光小火车。</li>
                  <li><strong>11:00 黄石寨</strong>：“不上黄石寨，枉到张家界”，环形栈道约 2 小时。</li>
                  <li><strong>15:00 返程</strong>：回市区乘高铁或飞机。</li>
                </ul>
                <h3>花费参考</h3>
                <p>人均 800~1500 元：门票 228 元（4 天有效），百龙天梯 72 元，小火车 38 元，住宿 150~300 元/晚。</p>
                <h3>注意事项</h3>
                <ul>
                  <li>景区较大，穿防滑徒步鞋，带足水和干粮。</li>
                  <li>环保车免费，看清线路方向以免走错。</li>
                  <li>时间充裕可加一天去天门山（玻璃栈道，门票另购）。</li>
                </ul>
                """,
                List.of("自然风光", "摄影打卡", "徒步探险"),
                List.of(
                        node(1, "森林公园门票站 → 金鞭溪（Day1）", "从森林公园门票站进山，沿金鞭溪徒步约 7.5 公里，看金鞭岩、水绕四门。", "3小时", 0, "门票 228 元四天有效，带身份证"),
                        node(2, "百龙天梯", "乘世界最高户外电梯上袁家界，66 秒直达山顶。", "0.5小时", 72, "旺季排队久，可错峰"),
                        node(3, "袁家界 · 天下第一桥 · 迷魂台", "《阿凡达》“哈利路亚悬浮山”原型，峰林云海。", "3小时", 0, "景区环保车免费，看清线路方向"),
                        node(4, "天子山（Day2）", "贺龙公园、御笔峰、仙女散花，视野开阔。", "2小时", 0, "可乘索道上山"),
                        node(5, "杨家界 · 乌龙寨", "险峻山寨与天然峰墙，适合探险。", "2小时", 0, "山路陡，穿防滑鞋"),
                        node(6, "十里画廊（Day3）", "三姊妹峰、采药老人等石峰，可乘观光小火车或徒步。", "1.5小时", 38, "小火车单程 38 元"),
                        node(7, "黄石寨", "“不上黄石寨，枉到张家界”，环形栈道约 2 小时。", "2小时", 0, "可索道上下，步行下山较累"),
                        node(8, "天门山（可选加一天）", "玻璃栈道、天门洞、99 道弯盘山公路、云梦仙顶。", "4小时", 278, "需另购票并提前预约"),
                        node(9, "返程", "从张家界市区乘高铁或飞机返程。", "1小时", 0, "张家界西站到市区约 20 分钟")
                ), tags, spots);

        // ============================ 8. 大理 ============================
        createGuide(author, "大理环洱海四日慢生活", "大理", "大理古城",
                "/images/guide/dali.jpg", 4, "SPRING", "COMFORT", 1500, 2500, "COUPLE", "LONG_HOLIDAY", 540,
                "四天三晚的大理慢生活：大理古城、崇圣寺三塔、喜洲古镇、海西生态廊道、双廊古镇、苍山，白族风情与苍山洱海一步到位。",
                """
                <p>大理的魅力在于慢。四天三晚的路线把古城、洱海、喜洲、双廊与苍山串起来，适合情侣和文艺青年。</p>
                <h3>Day 1 · 大理古城</h3>
                <p>人民路、洋人街、五华楼，晚上逛古城小店；夜宿古城内客栈。</p>
                <h3>Day 2 · 喜洲 + 海西生态廊道</h3>
                <ul>
                  <li><strong>09:00 崇圣寺三塔</strong>：大理地标，三塔倒影公园是经典机位。</li>
                  <li><strong>11:00 喜洲古镇</strong>：白族民居、严家大院、转角楼与稻田。</li>
                  <li><strong>14:30 海舌生态公园</strong>：洱海边的长堤，水杉与芦苇。</li>
                  <li><strong>16:30 海西生态廊道骑行</strong>：才村、龙龛码头看苍山倒影。</li>
                </ul>
                <h3>Day 3 · 洱海东岸</h3>
                <ul>
                  <li><strong>09:30 环海东路包车 / 自驾</strong>：小普陀、挖色、文笔村。</li>
                  <li><strong>14:00 双廊古镇</strong>：玉几岛、太阳宫，看苍山洱海日落。</li>
                </ul>
                <h3>Day 4 · 苍山 + 龙龛日出</h3>
                <ul>
                  <li><strong>07:00 龙龛码头日出</strong>：红杉、晨雾与朝阳。</li>
                  <li><strong>09:00 苍山洗马潭索道</strong>：俯瞰洱海全景，看高山杜鹃与冷杉。</li>
                  <li><strong>14:00 返程</strong>：回古城取行李，前往大理站 / 机场。</li>
                </ul>
                <h3>花费参考</h3>
                <p>人均 1500~2500 元：崇圣寺三塔 75 元，洗马潭索道约 200 元，租车 / 电动车约 200 元，客栈 200~500 元/晚。</p>
                <h3>注意事项</h3>
                <ul>
                  <li>大理紫外线强，注意防晒；早晚温差大带外套。</li>
                  <li>索道受天气影响可能停运，提前查看景区公告。</li>
                  <li>环洱海租电动车注意电量与还车时间。</li>
                </ul>
                """,
                List.of("人文历史", "摄影打卡", "休闲度假", "美食探店"),
                List.of(
                        node(1, "大理古城（Day1）", "人民路、洋人街、五华楼，晚上逛古城小店，喝一杯鲜花酿。", "3小时", 0, "烤乳扇、鲜花饼、酸辣鱼值得尝"),
                        node(2, "崇圣寺三塔", "大理地标，三塔倒影公园是经典机位。", "2小时", 75, "清晨或傍晚光线最好"),
                        node(3, "喜洲古镇（Day2）", "白族民居建筑群、严家大院、转角楼与稻田风光。", "2.5小时", 30, "喜洲破酥粑粑必吃"),
                        node(4, "海舌生态公园", "洱海边伸出的长堤，两侧是水杉与芦苇。", "1小时", 0, "风大注意保暖"),
                        node(5, "海西生态廊道骑行", "沿洱海西岸骑行，途经才村、龙龛码头，看苍山倒影。", "2小时", 50, "租自行车约 20~50 元/天"),
                        node(6, "双廊古镇（Day3）", "洱海东岸的观景小镇，玉几岛、太阳宫，看苍山洱海日落。", "2小时", 0, "日落前 1 小时到，注意防晒"),
                        node(7, "环海东路包车 / 自驾", "途经小普陀、挖色、文笔村，是洱海最美的一段路。", "3小时", 200, "租电动车约 50~80 元/天，注意电量"),
                        node(8, "龙龛码头日出（Day4）", "清晨红杉、晨雾与朝阳，是大理最治愈的画面。", "1小时", 0, "日出约 7:00~7:30，提前到占机位"),
                        node(9, "苍山洗马潭索道", "乘索道上苍山，俯瞰洱海全景，看高山杜鹃与冷杉。", "3小时", 200, "索道受天气影响可能停运，提前查"),
                        node(10, "返程", "返回大理古城取行李，前往大理站 / 机场。", "1小时", 0, "大理站到古城打车约 30 分钟")
                ), tags, spots);
    }

    private void createGuide(User author, String title, String destination, String scenicName, String coverImage,
                             int days, String season, String budgetLevel, int budgetMin, int budgetMax,
                             String travelType, String timeType, int views,
                             String summary, String content, List<String> tagNames,
                             List<RouteNode> nodes, Map<String, Tag> tags, Map<String, ScenicSpot> spots) {
        Guide guide = new Guide();
        guide.setUserId(author.getId());
        guide.setTitle(title);
        guide.setCoverImage(coverImage);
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
        // 节点配图：/images/nodes/{slug}/{seq}.jpg（slug 取自封面图文件名，如 xihu）
        String slug = coverImage == null ? "" : coverImage.substring(coverImage.lastIndexOf('/') + 1).replace(".jpg", "");
        for (RouteNode node : nodes) {
            node.setGuideId(guide.getId());
            node.setImageUrl("/images/nodes/" + slug + "/" + node.getSeq() + ".jpg");
            String[] timeInfo = NODE_TIMES.get(slug + "-" + node.getSeq());
            if (timeInfo != null) {
                node.setDay(Integer.parseInt(timeInfo[0]));
                node.setStartTime(timeInfo[1]);
            }
            routeNodeMapper.insert(node);
        }
        // 攻略相册：取前 6 个节点的配图
        if (!nodes.isEmpty()) {
            String gallery = nodes.stream().limit(6)
                    .map(RouteNode::getImageUrl)
                    .collect(Collectors.joining(","));
            guide.setImages(gallery);
            guideMapper.updateById(guide);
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
