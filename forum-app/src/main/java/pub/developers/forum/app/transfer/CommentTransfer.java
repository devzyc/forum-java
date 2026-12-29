package pub.developers.forum.app.transfer;

import org.springframework.util.ObjectUtils;
import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.api.response.comment.CommentPageResponse;
import pub.developers.forum.api.response.comment.UserCommentPageResponse;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Comment;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.entity.User;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
public class CommentTransfer {

    public static Comment toComment(CommentCreateRequest request, User user) {
        return Comment.builder()
                .content(request.getContent())
                .postsId(request.getPostsId())
                .replyId(request.getReplyId())
                .userId(user.getId())
                .build();
    }

    public static List<CommentPageResponse> toCommentPageResponses(List<Comment> comments, List<User> users, Boolean isReply) {
        return toCommentPageResponses(comments, users, isReply, comments);
    }

    /**
     * @param respondentSources 被回复人（replyReplyId 指向的评论）解析来源，分页查回复时目标评论可能不在本页，需由调用方补查后传入
     */
    public static List<CommentPageResponse> toCommentPageResponses(List<Comment> comments, List<User> users, Boolean isReply, List<Comment> respondentSources) {
        Map<Long, User> userMap = toUserMap(users);
        Map<Long, Comment> sourceMap = SafesUtil.ofList(respondentSources).stream()
                .collect(Collectors.toMap(Comment::getId, comment -> comment, (a, b) -> a));

        return SafesUtil.ofList(comments).stream().map(comment -> {
            CommentPageResponse.Commentator respondent = null;
            if (isReply && !ObjectUtils.isEmpty(comment.getReplyReplyId())) {
                Comment target = sourceMap.get(comment.getReplyReplyId());
                if (!ObjectUtils.isEmpty(target)) {
                    respondent = buildCommentator(userMap, target.getUserId());
                }
            }

            return CommentPageResponse.builder()
                    .id(comment.getId())
                    .createAt(comment.getCreateAt())
                    .content(comment.getContent())
                    .commentator(buildCommentator(userMap, comment.getUserId()))
                    .respondent(respondent)
                    .replyId(isReply ? comment.getReplyId() : null)
                    .commentLikeCount(comment.getCommentLikeCount())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 单条组装（create 接口返回新评论完整条目用），与列表接口列表项同款结构
     */
    public static CommentPageResponse toCommentResponse(Comment comment, User commentator, User respondent) {
        Map<Long, User> userMap = new HashMap<>();
        if (!ObjectUtils.isEmpty(commentator)) {
            userMap.put(commentator.getId(), commentator);
        }
        if (!ObjectUtils.isEmpty(respondent)) {
            userMap.put(respondent.getId(), respondent);
        }

        return CommentPageResponse.builder()
                .id(comment.getId())
                .createAt(comment.getCreateAt())
                .content(comment.getContent())
                .commentator(buildCommentator(userMap, comment.getUserId()))
                .respondent(ObjectUtils.isEmpty(respondent) ? null : buildCommentator(userMap, respondent.getId()))
                .replyId(comment.getReplyId())
                .commentLikeCount(comment.getCommentLikeCount())
                .build();
    }

    /**
     * 用户评论列表条目组装：被回复目标与帖子摘要由调用方批量补查后以 Map 传入，
     * respondent 楼中楼取 replyReplyId 作者、直接回一楼取楼主，与前端展示语义一致；
     * 存活帖子给全量摘要（含 id 与 createAt）；帖子已软删时给坍缩版摘要
     * （id 置 null，title/images/作者三件套/createAt 保留，支撑用户回看自己 UGC 的上下文）；
     * postsDeleted 显式区分两种形态，前端无需靠 posts.id 是否为 null 猜测；
     * 两张 Map 里都匹配不到的帖子（脏数据）摘要置 null，用户脏数据同 buildCommentator 口径返回 null
     */
    public static List<UserCommentPageResponse> toUserCommentPageResponses(List<Comment> comments,
                                                                          Map<Long, User> userMap,
                                                                          Map<Long, Comment> targetMap,
                                                                          Map<Long, Posts> postsMap,
                                                                          Map<Long, Posts> allPostsMap) {
        return SafesUtil.ofList(comments).stream().map(comment -> {
            Long targetId = ObjectUtils.isEmpty(comment.getReplyReplyId())
                    ? comment.getReplyId()
                    : comment.getReplyReplyId();
            Comment target = ObjectUtils.isEmpty(targetId) ? null : targetMap.get(targetId);

            Posts posts = postsMap.get(comment.getPostsId());
            UserCommentPageResponse.PostsSummary postsSummary = null;
            if (!ObjectUtils.isEmpty(posts)) {
                User postsAuthor = posts.getAuthor();
                postsSummary = UserCommentPageResponse.PostsSummary.builder()
                        .id(posts.getId())
                        .title(posts.getTitle())
                        // 无图恒为空数组下发；postAvatar 已废弃，摘要封面改取 images[0] 由前端自行处理
                        .images(posts.getImages() != null ? posts.getImages() : Collections.emptyList())
                        .authorId(posts.getAuthorId())
                        .authorNickname(ObjectUtils.isEmpty(postsAuthor) ? null : postsAuthor.getNickname())
                        .authorAvatar(ObjectUtils.isEmpty(postsAuthor) ? null : postsAuthor.getAvatar())
                        .createAt(posts.getCreateAt())
                        .build();
            } else {
                // 存活 Map 查不到时再查含已删的 Map：查到即为软删帖子，回坍缩版摘要（不带 id），仍查不到才是脏数据
                Posts deletedPosts = ObjectUtils.isEmpty(allPostsMap) ? null : allPostsMap.get(comment.getPostsId());
                if (!ObjectUtils.isEmpty(deletedPosts)) {
                    User postsAuthor = deletedPosts.getAuthor();
                    postsSummary = UserCommentPageResponse.PostsSummary.builder()
                            .title(deletedPosts.getTitle())
                            .images(deletedPosts.getImages() != null ? deletedPosts.getImages() : Collections.emptyList())
                            .authorId(deletedPosts.getAuthorId())
                            .authorNickname(ObjectUtils.isEmpty(postsAuthor) ? null : postsAuthor.getNickname())
                            .authorAvatar(ObjectUtils.isEmpty(postsAuthor) ? null : postsAuthor.getAvatar())
                            .createAt(deletedPosts.getCreateAt())
                            .build();
                }
            }

            return UserCommentPageResponse.builder()
                    .id(comment.getId())
                    .createAt(comment.getCreateAt())
                    .content(comment.getContent())
                    .replyId(comment.getReplyId())
                    .commentator(buildUserCommentator(userMap, comment.getUserId()))
                    .respondent(ObjectUtils.isEmpty(target) ? null : buildUserCommentator(userMap, target.getUserId()))
                    .posts(postsSummary)
                    .postsDeleted(ObjectUtils.isEmpty(posts) ? Boolean.TRUE : Boolean.FALSE)
                    .commentLikeCount(comment.getCommentLikeCount())
                    .build();
        }).collect(Collectors.toList());
    }

    private static Map<Long, User> toUserMap(List<User> users) {
        Map<Long, User> userMap = new HashMap<>();
        SafesUtil.ofList(users).forEach(user -> userMap.put(user.getId(), user));
        return userMap;
    }

    /**
     * 匹配不到用户（脏数据等）时返回 null，不做空对象兜底，保持出参“空即 null”的一致语义
     */
    private static CommentPageResponse.Commentator buildCommentator(Map<Long, User> userMap, Long uid) {
        User user = userMap.get(uid);
        if (ObjectUtils.isEmpty(user)) {
            return null;
        }

        return CommentPageResponse.Commentator.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
    }

    /**
     * 用户评论列表条目专用（UserCommentPageResponse.Commentator），口径与 buildCommentator 完全一致
     */
    private static UserCommentPageResponse.Commentator buildUserCommentator(Map<Long, User> userMap, Long uid) {
        User user = userMap.get(uid);
        if (ObjectUtils.isEmpty(user)) {
            return null;
        }

        return UserCommentPageResponse.Commentator.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
    }
}
