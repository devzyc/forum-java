package pub.developers.forum.infrastructure.transfer;

import pub.developers.forum.common.enums.FollowedTypeEn;
import pub.developers.forum.domain.entity.Like;
import pub.developers.forum.infrastructure.dal.dataobject.UserFollowDO;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
public class LikeTransfer {

    public static UserFollowDO toUserFollowDO(Like like) {
        return UserFollowDO.builder()
                .followedType(FollowedTypeEn.POSTS.getValue())
                .followed(like.getPostsId())
                .follower(like.getUserId())
                .build();
    }

    public static Like toLike(UserFollowDO userFollowDO) {
        Like like = Like.builder()
                .userId(userFollowDO.getFollower())
                .postsId(userFollowDO.getFollowed())
                .build();
        like.setCreateAt(userFollowDO.getCreateAt());
        like.setId(userFollowDO.getId());
        like.setUpdateAt(userFollowDO.getUpdateAt());

        return like;
    }
}
