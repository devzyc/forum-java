package pub.developers.forum.app.manager;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.api.enums.FeedSourceEn;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.article.ArticleScrollPageRequest;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.app.support.LoginUserContext;
import pub.developers.forum.app.transfer.ArticleTransfer;
import pub.developers.forum.common.enums.ArticleHotRuleEn;
import pub.developers.forum.common.enums.ConfigTypeEn;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Article;
import pub.developers.forum.domain.entity.Config;
import pub.developers.forum.domain.entity.User;
import pub.developers.forum.domain.entity.value.PostsFeedRow;
import pub.developers.forum.domain.entity.value.PostsPageQueryValue;
import pub.developers.forum.domain.repository.ArticleRepository;
import pub.developers.forum.domain.repository.ConfigRepository;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * 全站帖子「热门 + 时间倒序」混排推荐
 * <p>
 * 定位：给小程序端「发现 / 推荐」流用，命中规则为请求参数 mixRecommend=true（且未指定 tagId）。
 * <p>
 * 编排口径（三段式视图，分页是这条视图的连续切片）：
 * 1. 置顶区：当前登录用户近 {@link #SELF_WINDOW_MINUTES} 分钟内自己发的帖子，最多 {@link #SELF_MAX_COUNT} 条，
 *    实时查库并提到最前面（发完立刻刷新就能在第一位看到自己刚发的帖子，别人同秒发帖也压不过）；
 * 2. 混排池：服务端预生成的 {@link #BASE_SEQ_SIZE} 个坑位，热门位约七成、时间倒序位约三成，
 *    坑位内容覆盖最新 {@link #BASE_SEQ_SIZE} 条帖子，池子只存 id + 来源标记，出参时再回查帖子；
 * 3. 池外兜底：池子没覆盖到的更老帖子，按真实时间倒序继续吐（查询时排除池子里已经吐过的 id）。
 * <p>
 * 铁律：混排对<b>所有分页</b>生效，不存在「只有首屏混排、后面全是最时间序」的断层；只有池子之外才回归纯时间倒序。
 * <p>
 * 热门口径可运营切换：后台配置 ARTICLE_HOT_RULE（LIKE / COMMENT / TREND）优先，未配置时按天轮换；
 * 打分统一叠加「时间权重」+「随机抖动」，让老爆款仍能进池但难以长期霸榜，同时避免热门位过于机械；
 * 讨论热度保底：无论当前口径是哪个，评论数最高的 {@link #DISCUSS_TOP_COUNT} 条帖子都强制插队到
 * 混排池最前 —— 保证用户随便翻一两页就能看到讨论热烈的帖子。
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/25
 * @desc
 **/
@Slf4j
@Component
public class ArticleMixManager {

    /**
     * 混排池坑位数：热门位 + 时间位合计，池子至少完整覆盖这么多条最新帖子
     */
    private static final int BASE_SEQ_SIZE = 5000;

    /**
     * 热门位占比 7:3
     */
    private static final double HOT_RATIO = 0.7;

    /**
     * 交错桶大小：每个桶 10 个槽位（7 热门 + 3 时间流），桶内顺序随机
     */
    private static final int SLOT_BUCKET_SIZE = 10;

    /**
     * 单桶内的热门槽位数
     */
    private static final int SLOT_HOT_COUNT = 7;

    /**
     * 热门候选池上限（参与打分排序的帖子条数上限）
     */
    private static final int HOT_CANDIDATE_LIMIT = 4000;

    /**
     * 热门候选时间窗口（天）：窗口外的帖子不再进入热门候选
     */
    private static final int HOT_WINDOW_DAYS = 180;

    /**
     * 池子有效期（秒）：过期后由下一次请求惰性重建，保证新帖尽快进池
     */
    private static final long POOL_TTL_SECONDS = 60L;

    /**
     * 自己发帖置顶窗口（分钟）
     */
    private static final int SELF_WINDOW_MINUTES = 30;

    /**
     * 自己发帖置顶条数上限（连发多条也不刷屏）
     */
    private static final int SELF_MAX_COUNT = 3;

    /**
     * 时间权重尺度（天）：越老的帖子分数越低，老爆款仍能进池但难以长期霸榜
     */
    private static final double RECENCY_SCALE_DAYS = 30.0;

    /**
     * 热度随机抖动幅度（±15%）：避免每次重建池子热门顺序完全一致
     */
    private static final double JITTER_RATIO = 0.15;

    /**
     * 后台运营置顶帖阈值（默认 sort=1000，置顶时被置为 1）
     */
    private static final long PINNED_SORT = 1000L;

    /**
     * 讨论热度保底条数：评论数最高的 N 条帖子无视当前热门口径，强制插队到热门序列最前。
     * <p>
     * 口径按天轮换 + 随机抖动会让「吵架楼」类帖子在 LIKE/TREND 日完全沉底，用户刷首页时
     * 看不到任何讨论热烈的内容；保底只占池头一小段，不改变整体 7:3 混排比例与其余帖子相对顺序
     */
    private static final int DISCUSS_TOP_COUNT = 5;

    /**
     * 讨论保底最低评论数门槛：站内数据冷启动期（评论普遍稀少）不至于把零评论的帖子硬顶到前排
     */
    private static final long DISCUSS_MIN_COMMENTS = 3L;

    @Resource
    private ArticleRepository articleRepository;

    @Resource
    private ConfigRepository configRepository;

    @Resource
    private CosManager cosManager;

    /**
     * 池子重建锁，避免并发请求同时打 DB 重建池子
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * 全局共享的混排池（所有用户共用同一份编排结果，只存 id + 来源标记，出参时再回查帖子）
     */
    private volatile MixPool pool;

    /**
     * 混排分页：offset/limit 切的是「置顶区 + 混排池 + 池外兜底」这一整条视图
     *
     * @param request 滚动分页请求（offset/limit 已归一化）
     * @return 混排后的帖子列表
     */
    public ScrollPageResponseModel<ArticleUserPageResponse> page(ArticleScrollPageRequest request) {
        int offset = request.getOffset();
        int limit = request.getLimit();

        // 1. 置顶区：自己刚发的帖子，实时查库（池子有 TTL，刚发的帖子可能还没进池）
        List<Article> selfArticles = selfRecent();
        Set<Long> selfIds = SafesUtil.ofList(selfArticles).stream()
                .map(Article::getId)
                .collect(Collectors.toSet());

        // 2. 混排池：剔除已在置顶区出现的帖子，避免同一条帖子在列表里出现两次
        MixPool mixPool = pool();
        List<MixItem> items = new ArrayList<>(mixPool.getItems().size());
        for (MixItem item : mixPool.getItems()) {
            if (!selfIds.contains(item.getId())) {
                items.add(item);
            }
        }

        int prefixSize = selfArticles.size();
        List<Article> pageArticles = new ArrayList<>();
        Map<Long, String> sourceMap = new HashMap<>();
        int remain = limit;

        // 3. 置顶区切片
        if (offset < prefixSize) {
            int take = Math.min(remain, prefixSize - offset);
            for (int i = offset; i < offset + take; i++) {
                Article article = selfArticles.get(i);
                pageArticles.add(article);
                sourceMap.put(article.getId(), FeedSourceEn.SELF.getValue());
            }
            remain -= take;
        }

        // 4. 混排池切片
        int poolOffset = Math.max(0, offset - prefixSize);
        if (remain > 0 && poolOffset < items.size()) {
            int end = Math.min(items.size(), poolOffset + remain);
            List<Long> ids = new ArrayList<>();
            Map<Long, String> sliceSource = new HashMap<>();
            for (int i = poolOffset; i < end; i++) {
                MixItem item = items.get(i);
                ids.add(item.getId());
                sliceSource.put(item.getId(), item.getSource());
            }

            int before = pageArticles.size();
            for (Article article : articleRepository.listInIdsOrdered(ids)) {
                pageArticles.add(article);
                sourceMap.put(article.getId(), sliceSource.get(article.getId()));
            }
            remain -= (pageArticles.size() - before);
        }

        // 5. 池外兜底：池子没覆盖到的帖子按真实时间倒序继续吐（排除池子里已经吐过的 id，避免重复）
        if (remain > 0) {
            int tailOffset = Math.max(0, offset - prefixSize - items.size());
            PostsPageQueryValue tailQuery = PostsPageQueryValue.builder()
                    .excludeIds(mixPool.getIds())
                    .build();
            PageResult<Article> tail = articleRepository.pageByOffset(tailOffset, remain, tailQuery);
            for (Article article : SafesUtil.ofList(tail.getList())) {
                pageArticles.add(article);
                sourceMap.put(article.getId(), FeedSourceEn.TIME.getValue());
            }
        }

        List<ArticleUserPageResponse> responses = ArticleTransfer.toArticleUserPageResponses(pageArticles);
        Map<Long, String> videoKeyMap = new HashMap<>();
        for (Article article : pageArticles) {
            videoKeyMap.put(article.getId(), article.getVideoKey());
        }
        for (ArticleUserPageResponse response : responses) {
            response.setSource(sourceMap.get(response.getId()));
            response.setPlayUrl(cosManager.buildPlayUrl(videoKeyMap.get(response.getId())));
        }

        // hasMore 口径与现有滚动分页一致：本次返回条数达到 limit 即视为后面还有数据
        return ScrollPageResponseModel.build(responses, responses.size() >= limit);
    }

    /**
     * 自己近 {@link #SELF_WINDOW_MINUTES} 分钟内发的帖子（时间倒序，最多 {@link #SELF_MAX_COUNT} 条）
     */
    private List<Article> selfRecent() {
        User loginUser = LoginUserContext.getUser();
        if (ObjectUtils.isEmpty(loginUser)) {
            return new ArrayList<>();
        }

        Date since = new Date(System.currentTimeMillis() - SELF_WINDOW_MINUTES * 60L * 1000L);
        return articleRepository.listAuthorRecent(loginUser.getId(), since, SELF_MAX_COUNT);
    }

    /**
     * 取混排池：未过期直接复用，过期则加锁重建（并发下只有一个线程重建）
     */
    private MixPool pool() {
        MixPool current = pool;
        if (!ObjectUtils.isEmpty(current) && !current.expired()) {
            return current;
        }

        lock.lock();
        try {
            current = pool;
            if (!ObjectUtils.isEmpty(current) && !current.expired()) {
                return current;
            }
            MixPool fresh = build();
            pool = fresh;
            return fresh;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 构建混排池：最新帖子序列与热门候选两路来源，打分排序后交错编排
     */
    private MixPool build() {
        long now = System.currentTimeMillis();
        Random random = new Random();
        ArticleHotRuleEn rule = resolveHotRule();

        // 1. 最新帖子基准序列（轻量行，sort ASC：后台运营置顶帖天然排在最前）
        List<PostsFeedRow> latest = articleRepository.listFeedRows(BASE_SEQ_SIZE);

        // 2. 运营置顶帖单独拆出，永远在最前面，不参与热门 / 时间的交错
        List<PostsFeedRow> pinned = new ArrayList<>();
        List<PostsFeedRow> baseSeq = new ArrayList<>();
        Set<Long> pinnedIds = new HashSet<>();
        for (PostsFeedRow row : SafesUtil.ofList(latest)) {
            if (!ObjectUtils.isEmpty(row.getSort()) && row.getSort() < PINNED_SORT) {
                pinned.add(row);
                pinnedIds.add(row.getId());
            } else {
                baseSeq.add(row);
            }
        }

        // 3. 热门候选：时间窗口内按当前口径粗排（轻量行）
        //    窗口换算必须用「天 → 毫秒」= 24 * 60 * 60 * 1000，此前漏乘一个 60 会把
        //    HOT_WINDOW_DAYS 天错算成约 1/20 的窗口，几乎过滤掉全部热门候选导致混排退化为纯时间序
        Date since = new Date(now - HOT_WINDOW_DAYS * 24L * 60L * 60L * 1000L);
        List<PostsFeedRow> hotRows = articleRepository.listHotRows(since, rule.getValue(), HOT_CANDIDATE_LIMIT);

        // 4. 精排：口径分 × 时间权重 × 随机抖动
        List<ScoredRow> scored = new ArrayList<>();
        for (PostsFeedRow row : SafesUtil.ofList(hotRows)) {
            if (pinnedIds.contains(row.getId())) {
                continue;
            }
            scored.add(new ScoredRow(row, hotScore(row, rule, now, random)));
        }
        scored.sort(Comparator.comparingDouble(ScoredRow::getScore).reversed()
                .thenComparing(item -> item.getRow().getCreateAt(), Comparator.reverseOrder()));

        // 4.5 讨论热度保底：评论数最高的几条强制插队到精排序最前，其余保持热度分顺序；
        //     不管当天轮换上哪个口径，首页前两屏稳定可见讨论热烈的帖子
        List<ScoredRow> discussTop = pickDiscussTop(scored);
        if (!discussTop.isEmpty()) {
            Set<Long> discussIds = discussTop.stream().map(item -> item.getRow().getId())
                    .collect(Collectors.toSet());
            scored.removeIf(item -> discussIds.contains(item.getRow().getId()));
            discussTop.addAll(scored);
            scored = discussTop;
        }

        // 5. 时间序列：最新帖子序列的前 timeQuota 条
        //    最新的一批必须留在时间位：混排只是插队，不能把刚发的帖子随机甩到后面的分页，
        //    否则用户会看到「刚发的帖子不见了」，时间脉络也断了
        int poolSize = baseSeq.size();
        int hotQuota = (int) Math.round(poolSize * HOT_RATIO);
        int timeQuota = poolSize - hotQuota;
        List<PostsFeedRow> timeSeq = new ArrayList<>(baseSeq.subList(0, Math.min(timeQuota, baseSeq.size())));
        Set<Long> timeIds = timeSeq.stream().map(PostsFeedRow::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // 6. 热门序列：热门候选按热度分排序，排除已被时间序列占用的帖子
        //    热门位只插队「相对老」的内容（老爆款），不去抢最新帖子
        List<ScoredRow> hotSeq = new ArrayList<>();
        Set<Long> hotIds = new HashSet<>();
        for (ScoredRow item : scored) {
            if (hotSeq.size() >= hotQuota) {
                break;
            }
            if (timeIds.contains(item.getRow().getId())) {
                continue;
            }
            hotIds.add(item.getRow().getId());
            hotSeq.add(item);
        }

        // 7. 交错编排：每 10 个槽位一个桶，桶内 7 热门 + 3 时间流，桶内顺序随机
        List<MixItem> items = new ArrayList<>();
        for (PostsFeedRow row : pinned) {
            items.add(new MixItem(row.getId(), FeedSourceEn.TIME.getValue()));
        }

        int hotIndex = 0;
        int timeIndex = 0;
        int total = hotSeq.size() + timeSeq.size();
        int bucketCount = (total + SLOT_BUCKET_SIZE - 1) / SLOT_BUCKET_SIZE;
        for (int bucket = 0; bucket < bucketCount; bucket++) {
            List<Boolean> slots = new ArrayList<>();
            for (int i = 0; i < SLOT_BUCKET_SIZE; i++) {
                slots.add(i < SLOT_HOT_COUNT);
            }
            Collections.shuffle(slots, random);

            for (Boolean hotSlot : slots) {
                if (hotSlot) {
                    if (hotIndex < hotSeq.size()) {
                        items.add(new MixItem(hotSeq.get(hotIndex++).getRow().getId(), FeedSourceEn.HOT.getValue()));
                    } else if (timeIndex < timeSeq.size()) {
                        items.add(new MixItem(timeSeq.get(timeIndex++).getId(), FeedSourceEn.TIME.getValue()));
                    }
                } else {
                    if (timeIndex < timeSeq.size()) {
                        items.add(new MixItem(timeSeq.get(timeIndex++).getId(), FeedSourceEn.TIME.getValue()));
                    } else if (hotIndex < hotSeq.size()) {
                        items.add(new MixItem(hotSeq.get(hotIndex++).getRow().getId(), FeedSourceEn.HOT.getValue()));
                    }
                }
            }
        }

        // 8. 桶消费完还有剩余的，按热度分 / 时间顺序补在尾部（热门候选不足时的降级）
        while (hotIndex < hotSeq.size()) {
            items.add(new MixItem(hotSeq.get(hotIndex++).getRow().getId(), FeedSourceEn.HOT.getValue()));
        }
        while (timeIndex < timeSeq.size()) {
            items.add(new MixItem(timeSeq.get(timeIndex++).getId(), FeedSourceEn.TIME.getValue()));
        }

        Set<Long> poolIds = items.stream().map(MixItem::getId).collect(Collectors.toCollection(LinkedHashSet::new));
        log.info("重建混排池：规则={}，池子条数={}（热门 {} / 时间 {} / 运营置顶 {}）", rule.getValue(), items.size(),
                hotSeq.size(), timeSeq.size(), pinned.size());

        return new MixPool(items, poolIds, now);
    }

    /**
     * 讨论热度保底：从已打分的热门候选里挑评论数最高的前 {@link #DISCUSS_TOP_COUNT} 条
     * （评论数须 ≥{@link #DISCUSS_MIN_COMMENTS}，同评论数按发布时间倒序）。
     * <p>
     * 热门候选 SQL 本身就是近 {@link #HOT_WINDOW_DAYS} 天数据的 top {@link #HOT_CANDIDATE_LIMIT}，
     * 评论多的帖子必然在其中，内存挑选即可，不需要额外查库
     */
    private List<ScoredRow> pickDiscussTop(List<ScoredRow> scored) {
        return scored.stream()
                .filter(item -> commentCount(item.getRow()) >= DISCUSS_MIN_COMMENTS)
                .sorted(Comparator.comparingLong((ScoredRow item) -> commentCount(item.getRow())).reversed()
                        .thenComparing(item -> item.getRow().getCreateAt(), Comparator.reverseOrder()))
                .limit(DISCUSS_TOP_COUNT)
                .collect(Collectors.toList());
    }

    private long commentCount(PostsFeedRow row) {
        return ObjectUtils.isEmpty(row.getComments()) ? 0L : row.getComments();
    }

    /**
     * 热度打分：口径分 × 时间权重 × 随机抖动
     * <p>
     * 时间权重让越老的帖子分数越低（老爆款仍可能进池，但无法长期霸榜）；
     * 随机抖动打散「同分同序」的机械感，同时保证每次重建的热门位顺序不完全一致。
     */
    private double hotScore(PostsFeedRow row, ArticleHotRuleEn rule, long now, Random random) {
        long likes = ObjectUtils.isEmpty(row.getLikeCount()) ? 0L : row.getLikeCount();
        long comments = ObjectUtils.isEmpty(row.getComments()) ? 0L : row.getComments();
        long views = ObjectUtils.isEmpty(row.getViews()) ? 0L : row.getViews();
        long createAt = ObjectUtils.isEmpty(row.getCreateAt()) ? now : row.getCreateAt().getTime();
        long ageHours = Math.max(1L, (now - createAt) / (60L * 60L * 1000L));

        double base;
        switch (rule) {
            case COMMENT:
                // 评论数优先：讨论 / 吵架热度
                base = comments;
                break;
            case TREND:
                // 近期蹿升优先：互动量按发布时长衰减，新帖爆更占优（自带时间因子，不再叠加时间权重）
                base = (likes * 2 + comments * 2 + views * 0.2) / (ageHours + 2.0);
                break;
            case LIKE:
            default:
                base = likes;
                break;
        }

        double recency = rule == ArticleHotRuleEn.TREND ? 1.0
                : 1.0 / (1.0 + (ageHours / 24.0) / RECENCY_SCALE_DAYS);
        double jitter = 1.0 + (random.nextDouble() * 2 - 1) * JITTER_RATIO;

        return base * recency * jitter;
    }

    /**
     * 当前热门口径：运营配置优先（ARTICLE_HOT_RULE），未配置则按天轮换，避免长期只用一种口径
     */
    private ArticleHotRuleEn resolveHotRule() {
        try {
            List<Config> configs = configRepository.queryAvailable(Collections.singleton(ConfigTypeEn.ARTICLE_HOT_RULE.getValue()));
            for (Config config : SafesUtil.ofList(configs)) {
                ArticleHotRuleEn rule = ArticleHotRuleEn.getEntity(config.getContent());
                if (!ObjectUtils.isEmpty(rule)) {
                    return rule;
                }
            }
        } catch (Exception e) {
            log.warn("读取帖子热门规则配置失败，回退到按天轮换", e);
        }

        ArticleHotRuleEn[] rules = ArticleHotRuleEn.values();
        return rules[LocalDate.now().getDayOfYear() % rules.length];
    }

    /**
     * 混排池条目：帖子 id + 来源标记
     */
    @Getter
    @AllArgsConstructor
    private static class MixItem {

        private Long id;

        private String source;
    }

    /**
     * 混排池快照
     */
    @Getter
    @AllArgsConstructor
    private static class MixPool {

        private List<MixItem> items;

        /**
         * 池子里已经编排过的帖子 id：池外兜底查询时排除它们，避免同一条帖子出现两次
         */
        private Set<Long> ids;

        private long generatedAt;

        /**
         * 池子是否已过期
         */
        private boolean expired() {
            return System.currentTimeMillis() - generatedAt > POOL_TTL_SECONDS * 1000L;
        }
    }

    /**
     * 打分后的帖子行
     */
    @Getter
    @AllArgsConstructor
    private static class ScoredRow {

        private PostsFeedRow row;

        private double score;
    }

}