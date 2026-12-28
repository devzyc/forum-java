package pub.developers.forum.api.response.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 用户评论列表条目（个人空间「我的评论」等按用户维度查询用）
 *
 * @author Qiangqiang.Bian
 * @create 2020/12/26
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserCommentPageResponse implements Serializable {

    private Long id;

    /**评论正文内容*/
    private String content;

    private Date createAt;

    /**归属一级楼 id；null 表示本条目是一级评论，非 null 表示是回复*/
    private Long replyId;

    /**评论人*/
    private Commentator commentator;

    /**被回复人（仅回复条目有值：楼中楼取 replyReplyId 作者，直接回一楼取楼主；一级评论恒为 null）*/
    private Commentator respondent;

    /**所属帖子摘要（帖子已软删时为坍缩版：id 为 null，title/images/作者三件套/createAt 保留）*/
    private PostsSummary posts;

    /**挂载帖子是否已被其作者删除（true 时 posts 为坍缩摘要、不可跳详情页；前端以此字段判断，勿靠 posts.id 是否为 null 猜测）*/
    private Boolean postsDeleted;

    /**该评论条目被点赞数*/
    private Long commentLikeCount;

    /**当前登录用户是否已对该评论条目点赞（游客固定 false）*/
    private Boolean isCommentLiked;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Commentator {
        private Long id;
        private String nickname;
        private String avatar;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PostsSummary {
        private Long id;

        private String title;

        /**帖子图片图床 URL 列表，第一张为封面；无图时恒为空数组 []（不返回 null、不省略字段）*/
        private List<String> images;

        private Long authorId;

        private String authorNickname;

        private String authorAvatar;

        /**帖子创建时间*/
        private Date createAt;
    }

}
