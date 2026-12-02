package pub.developers.forum.facade.validator;

import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.common.enums.ErrorCodeEn;
import pub.developers.forum.common.support.CheckUtil;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
public class CommentValidator {

    /**
     * 评论内容长度上限，与前端输入框限制对齐
     */
    private static final Integer MAX_CONTENT_LENGTH = 1000;

    public static void create(CommentCreateRequest request) {
        CheckUtil.checkParamToast(request, "request");
        CheckUtil.checkParamToast(request.getPostsId(), "postsId");
        CheckUtil.checkParamToast(request.getContent(), "content");

        CheckUtil.isTrue(request.getContent().length() > MAX_CONTENT_LENGTH, ErrorCodeEn.COMMENT_CONTENT_TOO_LONG);
    }
}
