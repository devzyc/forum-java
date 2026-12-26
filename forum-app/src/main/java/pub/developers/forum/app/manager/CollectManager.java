package pub.developers.forum.app.manager;

import org.springframework.stereotype.Component;
import pub.developers.forum.app.support.IsLogin;
import pub.developers.forum.app.support.LoginUserContext;
import pub.developers.forum.common.enums.ErrorCodeEn;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.domain.entity.BasePosts;
import pub.developers.forum.domain.entity.Collect;
import pub.developers.forum.domain.repository.CollectRepository;
import pub.developers.forum.domain.repository.PostsRepository;

import javax.annotation.Resource;

/**
 * 帖子收藏（针对帖子的收藏；点赞走 LikeManager，两者互不相干）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
@Component
public class CollectManager {

    @Resource
    private CollectRepository collectRepository;

    @Resource
    private PostsRepository postsRepository;

    @IsLogin
    public Boolean collect(Long postsId) {
        Long userId = LoginUserContext.getUser().getId();

        BasePosts basePosts = postsRepository.get(postsId);
        CheckUtil.isEmpty(basePosts, ErrorCodeEn.POSTS_NOT_EXIST);

        Collect exist = collectRepository.get(postsId, userId);
        CheckUtil.isNotEmpty(exist, ErrorCodeEn.REPEAT_OPERATION);

        collectRepository.save(Collect.builder()
                .postsId(postsId)
                .userId(userId)
                .build());

        return Boolean.TRUE;
    }

    @IsLogin
    public Boolean cancel(Long postsId) {
        Long userId = LoginUserContext.getUser().getId();

        Collect exist = collectRepository.get(postsId, userId);
        CheckUtil.isEmpty(exist, ErrorCodeEn.OPERATION_DATA_NOT_EXIST);

        collectRepository.delete(exist.getId());

        return Boolean.FALSE;
    }

}
