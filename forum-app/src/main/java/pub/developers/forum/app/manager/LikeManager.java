package pub.developers.forum.app.manager;

import org.springframework.stereotype.Component;
import pub.developers.forum.api.response.like.LikeToggleResponse;
import pub.developers.forum.app.support.IsLogin;
import pub.developers.forum.app.support.LoginUserContext;
import pub.developers.forum.app.support.Pair;
import pub.developers.forum.common.enums.ErrorCodeEn;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.common.support.EventBus;
import pub.developers.forum.domain.entity.BasePosts;
import pub.developers.forum.domain.entity.Like;
import pub.developers.forum.domain.repository.LikeRepository;
import pub.developers.forum.domain.repository.PostsRepository;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
@Component
public class LikeManager {

    @Resource
    private LikeRepository likeRepository;

    @Resource
    private PostsRepository postsRepository;

    @IsLogin
    public Long like(Long postsId) {
        Long userId = LoginUserContext.getUser().getId();

        BasePosts basePosts = postsRepository.get(postsId);
        CheckUtil.isEmpty(basePosts, ErrorCodeEn.POSTS_NOT_EXIST);
        // 禁止自赞：文章作者本人不能给自己的文章点赞
        CheckUtil.isTrue(Objects.equals(basePosts.getAuthorId(), userId), ErrorCodeEn.POSTS_SELF_LIKE_NOT_ALLOWED);

        Like like = likeRepository.get(postsId, userId);
        CheckUtil.isNotEmpty(like, ErrorCodeEn.REPEAT_OPERATION);

        likeRepository.save(Like.builder()
                .postsId(postsId)
                .userId(userId)
                .build());
        postsRepository.increaseLikeCount(postsId, basePosts.getUpdateAt());

        EventBus.emit(EventBus.Topic.LIKE_CREATE, Pair.build(userId, postsId));

        return basePosts.getLikeCount() + 1;
    }

    @IsLogin
    public Long unlike(Long postsId) {
        Like like = likeRepository.get(postsId, LoginUserContext.getUser().getId());
        CheckUtil.isEmpty(like, ErrorCodeEn.OPERATION_DATA_NOT_EXIST);

        BasePosts basePosts = postsRepository.get(postsId);
        CheckUtil.isEmpty(basePosts, ErrorCodeEn.POSTS_NOT_EXIST);

        likeRepository.delete(like.getId());
        postsRepository.decreaseLikeCount(postsId, basePosts.getUpdateAt());

        return basePosts.getLikeCount() - 1;
    }

    @IsLogin
    public Boolean isLiking(Long postsId) {
        Like like = likeRepository.get(postsId, LoginUserContext.getUser().getId());

        return like != null;
    }

    /**
     * 点赞/取消点赞二合一：后端按当前用户实际点赞记录翻转，加减全由后端计算
     */
    @IsLogin
    public LikeToggleResponse toggle(Long postsId) {
        Long userId = LoginUserContext.getUser().getId();
        Like like = likeRepository.get(postsId, userId);

        BasePosts basePosts = postsRepository.get(postsId);
        CheckUtil.isEmpty(basePosts, ErrorCodeEn.POSTS_NOT_EXIST);

        // 已点赞 → 取消点赞：删记录、减计数，不发通知事件
        if (like != null) {
            likeRepository.delete(like.getId());
            postsRepository.decreaseLikeCount(postsId, basePosts.getUpdateAt());
            return LikeToggleResponse.builder()
                    .isLiking(Boolean.FALSE)
                    .likeCount(basePosts.getLikeCount() - 1)
                    .build();
        }

        // 未点赞 → 点赞：先拦自赞，再插记录、加计数、发通知事件
        // 取消点赞分支不拦：存量自赞记录必须允许取消
        CheckUtil.isTrue(Objects.equals(basePosts.getAuthorId(), userId), ErrorCodeEn.POSTS_SELF_LIKE_NOT_ALLOWED);

        likeRepository.save(Like.builder()
                .postsId(postsId)
                .userId(userId)
                .build());
        postsRepository.increaseLikeCount(postsId, basePosts.getUpdateAt());
        EventBus.emit(EventBus.Topic.LIKE_CREATE, Pair.build(userId, postsId));

        return LikeToggleResponse.builder()
                .isLiking(Boolean.TRUE)
                .likeCount(basePosts.getLikeCount() + 1)
                .build();
    }

}
