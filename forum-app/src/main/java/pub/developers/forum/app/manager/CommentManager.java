package pub.developers.forum.app.manager;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.api.response.comment.CommentAnchorContextResponse;
import pub.developers.forum.api.response.comment.CommentPageListResponse;
import pub.developers.forum.api.response.comment.CommentPageResponse;
import pub.developers.forum.api.response.comment.UserCommentPageResponse;
import pub.developers.forum.app.support.IsLogin;
import pub.developers.forum.app.support.LoginUserContext;
import pub.developers.forum.app.support.Pair;
import pub.developers.forum.app.transfer.CommentTransfer;
import pub.developers.forum.common.enums.ErrorCodeEn;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.common.support.EventBus;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.BasePosts;
import pub.developers.forum.domain.entity.Comment;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.entity.User;
import pub.developers.forum.domain.repository.CommentLikeRepository;
import pub.developers.forum.domain.repository.CommentRepository;
import pub.developers.forum.domain.repository.PostsRepository;
import pub.developers.forum.domain.repository.UserRepository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
@Component
public class CommentManager {

    /**
     * 评论列表接口每楼随带的回复预览条数，更多回复走 GET /comment-rest/{commentId}/replies 分页子接口
     */
    private static final Integer REPLY_PREVIEW_LIMIT = 5;

    @Resource
    private CommentRepository commentRepository;

    @Resource
    private CommentLikeRepository commentLikeRepository;

    @Resource
    private PostsRepository postsRepository;

    @Resource
    private UserRepository userRepository;

    @IsLogin
    @Transactional(rollbackFor = Exception.class)
    public CommentPageResponse create(CommentCreateRequest request) {
        BasePosts posts = postsRepository.get(request.getPostsId());
        CheckUtil.isEmpty(posts, ErrorCodeEn.POSTS_NOT_EXIST);

        Comment comment = CommentTransfer.toComment(request, LoginUserContext.getUser());

        User respondent = null;
        if (!ObjectUtils.isEmpty(comment.getReplyId())) {
            Comment reply = commentRepository.get(comment.getReplyId());
            CheckUtil.isEmpty(reply, ErrorCodeEn.COMMENT_NOT_EXIST);
            CheckUtil.isFalse(reply.getPostsId().equals(request.getPostsId()), ErrorCodeEn.COMMENT_POSTS_NOT_EXIST);

            if (!ObjectUtils.isEmpty(reply.getReplyId())) {
                comment.setReplyReplyId(reply.getId());
                comment.setReplyId(reply.getReplyId());
            }

            // 被回复人信息（无论被回复的是一楼还是二楼，都取被回复评论的作者），供返回条目的 respondent 字段使用
            respondent = userRepository.get(reply.getUserId());
        }

        // 保存
        commentRepository.save(comment);

        // 只有一级评论才增加帖子评论数：列表/详情接口返回的 comments 语义是“对本篇文章的评论数”，
        // 二次盖楼的回复不参与统计（回复数已随评论列表接口每楼的 replyCount 下发）
        if (ObjectUtils.isEmpty(comment.getReplyId())) {
            postsRepository.increaseComments(posts.getId(), posts.getUpdateAt());
        }

        Map<String, Object> msg = new HashMap<>();
        msg.put("commenter", LoginUserContext.getUser().getId());
        msg.put("comment", comment);
        EventBus.emit(EventBus.Topic.COMMENT_CREATE, msg);

        // 返回新评论完整条目（与列表接口列表项同款结构，含归并后的 replyId），供前端本地追加渲染、免重拉全量列表
        CommentPageResponse response = CommentTransfer.toCommentResponse(comment, LoginUserContext.getUser(), respondent);
        // 新建评论尚无任何点赞，计数与点赞态固定给初值，避免出参为 null
        response.setCommentLikeCount(0L);
        response.setIsCommentLiked(Boolean.FALSE);
        return response;
    }

    /**
     * 评论列表：正常模式为指定帖子的一级评论分页（offset + limit 滚动分页），
     * offset/limit 已在 CommentScrollPageRequest 中静默归一化；数据拉空直接返回空列表不报错，
     * 并发新增导致的条目重复由前端按 id 去重；每楼随带前 REPLY_PREVIEW_LIMIT 条回复预览与回复总数 replyCount。
     * 帖子已被作者软删（或 id 无效）时进入墓碑模式：isPostsDeleted=true，comments 仅含当前登录用户本人
     * 在该帖子下写过的全部评论（一级评论与楼中楼拍平，只带 id/content/createAt，无对话上下文与点赞态），
     * 无分页语义（hasMore 恒 false）；游客返回空列表
     */
    public CommentPageListResponse page(Long postsId, Integer offset, Integer limit) {
        // 帖子不存在（已被作者软删或 id 无效）：墓碑模式，只还评论作者自己的 UGC 正文，不给对话上下文
        if (ObjectUtils.isEmpty(postsRepository.get(postsId))) {
            return buildTombstone(postsId);
        }

        PageResult<Comment> pageResult = commentRepository.pageByOffset(offset, limit, postsId);

        List<Comment> firstFloorComments = SafesUtil.ofList(pageResult.getList());
        if (firstFloorComments.isEmpty()) {
            return CommentPageListResponse.build(Boolean.FALSE, new ArrayList<>(), Boolean.FALSE);
        }

        // 本次返回条数达到 limit 视为后面可能还有数据，已到末尾则为 false
        Boolean hasMore = firstFloorComments.size() >= limit;

        // 批量查当前页一楼下的全部回复：按楼分组计数（replyCount）+ 截断出预览子集
        List<Comment> replies = SafesUtil.ofList(commentRepository.queryInReplyIds(
                firstFloorComments.stream().map(Comment::getId).collect(Collectors.toSet())));
        Map<Long, List<Comment>> repliesByFloor = replies.stream()
                .collect(Collectors.groupingBy(Comment::getReplyId, HashMap::new, Collectors.toList()));

        List<Comment> previewReplies = new ArrayList<>();
        repliesByFloor.forEach((floorId, floorReplies) ->
                previewReplies.addAll(floorReplies.subList(0, Math.min(REPLY_PREVIEW_LIMIT, floorReplies.size()))));

        Set<Long> userIds = new HashSet<>();
        firstFloorComments.forEach(comment -> userIds.add(comment.getUserId()));
        replies.forEach(comment -> userIds.add(comment.getUserId()));
        List<User> users = userRepository.queryByIds(new ArrayList<>(userIds));

        // respondent 解析来源传全量回复，避免截断导致“被炆目标不在预览子集”时丢失被回复人信息
        List<CommentPageResponse> previewResponses = CommentTransfer.toCommentPageResponses(previewReplies, users, true, replies);
        Map<Long, List<CommentPageResponse>> previewResponsesByFloor = previewResponses.stream()
                .collect(Collectors.groupingBy(CommentPageResponse::getReplyId, HashMap::new, Collectors.toList()));

        // 转换保序（与一楼查询的 create_at desc 顺序一一对应），不能走 Map 收集，否则排序丢失
        List<CommentPageResponse> responses = CommentTransfer.toCommentPageResponses(firstFloorComments, users, false);

        // 评论点赞态回填：一楼与回复预览同口径，各自一次批量查库
        fillCommentLikeState(responses);
        fillCommentLikeState(previewResponses);

        for (int i = 0; i < responses.size(); i++) {
            CommentPageResponse response = responses.get(i);
            Long floorId = firstFloorComments.get(i).getId();

            List<CommentPageResponse> floorPreview = previewResponsesByFloor.getOrDefault(floorId, new ArrayList<>());
            floorPreview.forEach(floorResponse -> floorResponse.setReplies(new ArrayList<>()));

            response.setReplies(floorPreview);
            response.setReplyCount((long) repliesByFloor.getOrDefault(floorId, new ArrayList<>()).size());
        }

        return CommentPageListResponse.build(Boolean.FALSE, responses, hasMore);
    }

    /**
     * 墓碑模式列表组装：只取当前登录用户本人在该帖子下的全部评论（含楼中楼）拍平，仅 id/content/createAt；
     * 游客或未写过评论时返回空列表
     */
    private CommentPageListResponse buildTombstone(Long postsId) {
        User loginUser = LoginUserContext.getUser();
        if (ObjectUtils.isEmpty(loginUser)) {
            return CommentPageListResponse.build(Boolean.TRUE, new ArrayList<>(), Boolean.FALSE);
        }

        List<CommentPageResponse> responses = SafesUtil.ofList(commentRepository.queryByPostsIdAndUserId(postsId, loginUser.getId()))
                .stream()
                .map(comment -> CommentPageResponse.builder()
                        .id(comment.getId())
                        .content(comment.getContent())
                        .createAt(comment.getCreateAt())
                        .build())
                .collect(Collectors.toList());

        return CommentPageListResponse.build(Boolean.TRUE, responses, Boolean.FALSE);
    }

    /**
     * 分页查询指定一级评论下的回复列表（offset + limit 滚动分页）
     */
    public ScrollPageResponseModel<CommentPageResponse> pageReplies(Long commentId, Integer offset, Integer limit) {
        CheckUtil.isEmpty(commentRepository.get(commentId), ErrorCodeEn.COMMENT_NOT_EXIST);

        PageResult<Comment> pageResult = commentRepository.pageRepliesByOffset(offset, limit, commentId);

        List<Comment> replies = SafesUtil.ofList(pageResult.getList());
        if (replies.isEmpty()) {
            return ScrollPageResponseModel.build(new ArrayList<>(), Boolean.FALSE);
        }

        return ScrollPageResponseModel.build(buildReplyEntries(replies), replies.size() >= limit);
    }

    /**
     * 分页查询指定用户名下的全部评论（含一级评论与回复，offset + limit 滚动分页，create_at 倒序）
     * 每条目随带所属帖子摘要 posts 与被回复人 respondent（仅回复条目有值）；
     * 存活帖子给全量摘要（含 id 与 createAt），帖子已被作者软删时给坍缩版摘要
     * （id 为 null，title/headImg/作者三件套/createAt 保留，支撑用户回看自己 UGC 的上下文）；
     * 数据拉空直接返回空列表不报错，并发新增导致的条目重复由前端按 id 去重
     */
    public ScrollPageResponseModel<UserCommentPageResponse> pageByUser(Long userId, Integer offset, Integer limit) {
        CheckUtil.isEmpty(userRepository.get(userId), ErrorCodeEn.USER_NOT_EXIST);

        PageResult<Comment> pageResult = commentRepository.pageByUserId(offset, limit, userId);

        List<Comment> comments = SafesUtil.ofList(pageResult.getList());
        if (comments.isEmpty()) {
            return ScrollPageResponseModel.build(new ArrayList<>(), Boolean.FALSE);
        }

        // 本次返回条数达到 limit 视为后面可能还有数据，已到末尾则为 false
        Boolean hasMore = comments.size() >= limit;

        // 被回复目标补查：楼中楼取 replyReplyId、直接回一楼取 replyId，与前端展示语义一致
        Set<Long> targetIds = comments.stream()
                .map(comment -> ObjectUtils.isEmpty(comment.getReplyReplyId())
                        ? comment.getReplyId()
                        : comment.getReplyReplyId())
                .filter(targetId -> !ObjectUtils.isEmpty(targetId))
                .collect(Collectors.toSet());
        Map<Long, Comment> targetMap = targetIds.isEmpty() ? new HashMap<>() :
                SafesUtil.ofList(commentRepository.queryInIds(targetIds)).stream()
                        .collect(Collectors.toMap(Comment::getId, target -> target, (a, b) -> a));

        // 评论人 + 被回复人用户信息一次批量查库
        Set<Long> userIds = new HashSet<>();
        comments.forEach(comment -> userIds.add(comment.getUserId()));
        targetMap.values().forEach(target -> userIds.add(target.getUserId()));
        Map<Long, User> userMap = SafesUtil.ofList(userRepository.queryByIds(new ArrayList<>(userIds))).stream()
                .collect(Collectors.toMap(User::getId, user -> user, (a, b) -> a));

        // 所属帖子摘要补查（含封面与作者信息）：存活 Map 过滤软删，全量 Map 不过滤，
        // 两张 Map 差集即为已删帖子，由 Transfer 回坍缩版摘要（id 为 null）
        Set<Long> postsIds = comments.stream().map(Comment::getPostsId).collect(Collectors.toSet());
        Map<Long, Posts> postsMap = SafesUtil.ofList(postsRepository.queryPostsInIds(postsIds)).stream()
                .collect(Collectors.toMap(Posts::getId, posts -> posts, (a, b) -> a));
        Map<Long, Posts> allPostsMap = SafesUtil.ofList(postsRepository.queryPostsInIdsIncludeDeleted(postsIds)).stream()
                .collect(Collectors.toMap(Posts::getId, posts -> posts, (a, b) -> a));

        List<UserCommentPageResponse> responses = CommentTransfer.toUserCommentPageResponses(comments, userMap, targetMap, postsMap, allPostsMap);

        fillUserCommentLikeState(responses);

        return ScrollPageResponseModel.build(responses, hasMore);
    }

    /**
     * 查询某条评论的锚定上下文：目标是一级楼时锚定条目即它自己，无二级楼分页段；
     * 目标是二级楼时返回所属一楼全貌 + 该楼二级楼从最早一条到目标为止的时间正序分页段，
     * 分页查询与 pageReplies 走同一条 DAO 查询，排序口径天然一致，前端两段可直接拼接无需去重
     */
    public CommentAnchorContextResponse context(Long commentId, Long postsId, Integer offset, Integer limit) {
        // 目标评论必须存在且未删除（queryInIds 过滤 is_delete=0），已删除/不存在统一按评论不存在处理
        List<Comment> targets = SafesUtil.ofList(commentRepository.queryInIds(Collections.singleton(commentId)));
        Comment target = targets.isEmpty() ? null : targets.get(0);
        CheckUtil.isEmpty(target, ErrorCodeEn.COMMENT_NOT_EXIST);

        // 帖子 id 归属校验：入参携带且与评论归属不一致时明确报错，避免锚到别的帖子的数据
        if (!ObjectUtils.isEmpty(postsId)) {
            CheckUtil.isFalse(postsId.equals(target.getPostsId()), ErrorCodeEn.COMMENT_POSTS_NOT_EXIST);
        }

        // 目标是一级楼：锚定条目即它自己，replies 恒为空数组、hasMore 恒为 false、targetIndex 置空
        if (ObjectUtils.isEmpty(target.getReplyId())) {
            CommentAnchorContextResponse response = CommentAnchorContextResponse.builder()
                    .floor(buildFloorEntry(target, commentRepository.countByReplyId(target.getId())))
                    .replies(new ArrayList<>())
                    .hasMore(Boolean.FALSE)
                    .build();

            fillCommentLikeState(Collections.singletonList(response.getFloor()));
            return response;
        }

        // 所属一级楼同样要求未删除，被删时锚定区域无意义，按评论不存在处理
        List<Comment> floors = SafesUtil.ofList(commentRepository.queryInIds(Collections.singleton(target.getReplyId())));
        Comment floor = floors.isEmpty() ? null : floors.get(0);
        CheckUtil.isEmpty(floor, ErrorCodeEn.COMMENT_NOT_EXIST);

        PageResult<Comment> pageResult = commentRepository.pageRepliesByOffset(offset, limit, floor.getId());
        List<Comment> replies = SafesUtil.ofList(pageResult.getList());

        CommentAnchorContextResponse response = CommentAnchorContextResponse.builder()
                .floor(buildFloorEntry(floor, commentRepository.countByReplyId(floor.getId())))
                .replies(replies.isEmpty() ? new ArrayList<>() : buildReplyEntries(replies))
                .hasMore(replies.size() >= limit)
                // targetIndex 计数 SQL 的排序键与分页查询的 order by 完全一致（create_at + id 兜底），序号与分页段天然对齐
                .targetIndex(commentRepository.countRepliesBefore(floor.getId(), target.getId(), target.getCreateAt()))
                .build();

        fillCommentLikeState(Collections.singletonList(response.getFloor()));
        return response;
    }

    /**
     * 二级楼分页段条目组装：被回复人（replyReplyId）可能不在本页，补查后再解析 respondent，
     * 转换后 replies 置空避免体积翻倍，最后回填点赞态
     */
    private List<CommentPageResponse> buildReplyEntries(List<Comment> replies) {
        Set<Long> targetIds = replies.stream()
                .map(Comment::getReplyReplyId)
                .filter(targetId -> !ObjectUtils.isEmpty(targetId))
                .collect(Collectors.toSet());
        List<Comment> targets = targetIds.isEmpty() ? new ArrayList<>() : commentRepository.queryInIds(targetIds);

        Set<Long> userIds = new HashSet<>();
        replies.forEach(comment -> userIds.add(comment.getUserId()));
        targets.forEach(comment -> userIds.add(comment.getUserId()));
        List<User> users = userRepository.queryByIds(new ArrayList<>(userIds));

        List<CommentPageResponse> responses = CommentTransfer.toCommentPageResponses(replies, users, true, targets);
        responses.forEach(response -> response.setReplies(new ArrayList<>()));

        fillCommentLikeState(responses);

        return responses;
    }

    /**
     * 一级楼条目组装：与评论列表一楼同款结构（replyId 为 null、replies 置空、replyCount 下发该楼回复总数）
     */
    private CommentPageResponse buildFloorEntry(Comment floor, Long replyCount) {
        List<User> users = userRepository.queryByIds(Collections.singletonList(floor.getUserId()));

        CommentPageResponse response = CommentTransfer.toCommentPageResponses(
                Collections.singletonList(floor), users, false).get(0);
        response.setReplies(new ArrayList<>());
        response.setReplyCount(replyCount);

        return response;
    }

    /**
     * 回填评论条目的点赞态：登录用户一次批量查库，游客/脏 token 恒 false 不查库
     * commentLikeCount 已随实体转换带出，此处只补 isCommentLiked
     */
    private void fillCommentLikeState(List<CommentPageResponse> responses) {
        if (ObjectUtils.isEmpty(responses)) {
            return;
        }

        User loginUser = LoginUserContext.getUser();
        if (ObjectUtils.isEmpty(loginUser)) {
            responses.forEach(response -> response.setIsCommentLiked(Boolean.FALSE));
            return;
        }

        Set<Long> commentIds = responses.stream()
                .map(CommentPageResponse::getId)
                .collect(Collectors.toSet());
        Set<Long> likedCommentIds = commentLikeRepository.getLikedCommentIds(loginUser.getId(), commentIds);
        responses.forEach(response -> response.setIsCommentLiked(likedCommentIds.contains(response.getId())));
    }

    /**
     * 回填用户评论列表条目的点赞态：口径与 fillCommentLikeState 完全一致，仅出参类型不同
     */
    private void fillUserCommentLikeState(List<UserCommentPageResponse> responses) {
        if (ObjectUtils.isEmpty(responses)) {
            return;
        }

        User loginUser = LoginUserContext.getUser();
        if (ObjectUtils.isEmpty(loginUser)) {
            responses.forEach(response -> response.setIsCommentLiked(Boolean.FALSE));
            return;
        }

        Set<Long> commentIds = responses.stream()
                .map(UserCommentPageResponse::getId)
                .collect(Collectors.toSet());
        Set<Long> likedCommentIds = commentLikeRepository.getLikedCommentIds(loginUser.getId(), commentIds);
        responses.forEach(response -> response.setIsCommentLiked(likedCommentIds.contains(response.getId())));
    }
}
