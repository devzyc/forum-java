package pub.developers.forum.api.response.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 帖子评论列表出参（GET /article-rest/comments/{articleId}）
 * <p>
 * isPostsDeleted = true 时为墓碑模式：所属帖子已被其作者删除，comments 仅含当前登录用户本人
 * 在该帖子下写过的全部评论（一级评论与楼中楼拍平，只带 id/content/createAt，
 * 不含 replies/respondent/replyCount 等对话上下文，不回点赞态），供前端展示“帖子已删除”
 * 横幅与复制入口；hasMore 恒为 false，无分页语义
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/13
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentPageListResponse implements Serializable {

    /** 所属帖子是否已被其作者删除（true 时 comments 为墓碑模式返回内容） */
    private Boolean isPostsDeleted;

    /** 评论列表：正常模式为一楼分页条目，墓碑模式为登录用户本人的全部评论拍平条目 */
    private List<CommentPageResponse> comments;

    /** 是否还有更多数据（墓碑模式恒 false） */
    private Boolean hasMore;

    public static CommentPageListResponse build(Boolean isPostsDeleted, List<CommentPageResponse> comments, Boolean hasMore) {
        CommentPageListResponse result = new CommentPageListResponse();
        result.setIsPostsDeleted(isPostsDeleted);
        result.setComments(comments);
        result.setHasMore(hasMore);

        return result;
    }

}
