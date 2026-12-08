package pub.developers.forum.app.transfer;

import org.springframework.util.ObjectUtils;
import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.api.response.comment.CommentPageResponse;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Comment;
import pub.developers.forum.domain.entity.User;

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
}
