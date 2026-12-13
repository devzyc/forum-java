package pub.developers.forum.infrastructure;

import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.common.enums.AuditStateEn;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.BasePosts;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.entity.User;
import pub.developers.forum.domain.repository.PostsRepository;
import pub.developers.forum.infrastructure.dal.dao.PostsDAO;
import pub.developers.forum.infrastructure.dal.dao.UserDAO;
import pub.developers.forum.infrastructure.dal.dataobject.PostsDO;
import pub.developers.forum.infrastructure.transfer.PostsTransfer;
import pub.developers.forum.infrastructure.transfer.UserTransfer;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
@Repository
public class PostsRepositoryImpl implements PostsRepository {

    @Resource
    private PostsDAO postsDAO;

    @Resource
    private UserDAO userDAO;

    @Override
    public BasePosts get(Long id) {
        return PostsTransfer.toBasePosts(postsDAO.get(id));
    }

    @Override
    public List<BasePosts> queryInIds(Set<Long> ids) {
        return PostsTransfer.toBasePostsList(postsDAO.queryInIds(ids));
    }

    @Override
    public List<Posts> queryPostsInIds(Set<Long> ids) {
        return toPostsFillAuthor(postsDAO.queryInIds(ids));
    }

    @Override
    public List<Posts> queryPostsInIdsIncludeDeleted(Set<Long> ids) {
        return toPostsFillAuthor(postsDAO.queryInIdsIncludeDeleted(ids));
    }

    /**
     * 批量拉作者用户信息后转领域实体：toPostsList 组装时按 authorId 匹配回填 author
     */
    private List<Posts> toPostsFillAuthor(List<PostsDO> postsDOS) {
        if (ObjectUtils.isEmpty(postsDOS)) {
            return new ArrayList<>();
        }

        Set<Long> authorIds = SafesUtil.ofList(postsDOS).stream()
                .map(PostsDO::getAuthorId)
                .filter(authorId -> !ObjectUtils.isEmpty(authorId))
                .collect(Collectors.toSet());
        List<User> users = ObjectUtils.isEmpty(authorIds)
                ? new ArrayList<>()
                : UserTransfer.toUsers(userDAO.queryInIds(authorIds));

        return PostsTransfer.toPostsList(postsDOS, users, new ArrayList<>(), new ArrayList<>());
    }

    @Override
    public List<Long> getAllIdByAuthorId(Long authorId) {
        return postsDAO.getAllIdByAuthorId(authorId, AuditStateEn.PASS.getValue());
    }

    @Override
    public void increaseComments(Long id, Date updateAt) {
        postsDAO.increaseComments(id, updateAt);
    }

    @Override
    public void decreaseComments(Long id, Date updateAt) {
        postsDAO.decreaseComments(id, updateAt);
    }

    @Override
    public void increaseViews(Long id, Date updateAt) {
        postsDAO.increaseViews(id, updateAt);
    }

    @Override
    public void increaseLikeCount(Long id, Date updateAt) {
        postsDAO.increaseLikeCount(id, updateAt);
    }

    @Override
    public void decreaseLikeCount(Long id, Date updateAt) {
        postsDAO.decreaseLikeCount(id, updateAt);
    }

    @Override
    public void delete(Long id) {
        postsDAO.delete(id);
    }

    @Override
    public void update(BasePosts basePosts) {
        PostsDO postsDO = PostsDO.builder()
                .sort(basePosts.getSort())
                .top(basePosts.getTop())
                .marrow(basePosts.getMarrow())
                .official(basePosts.getOfficial())
                .build();
        if (!ObjectUtils.isEmpty(basePosts.getAuditState())) {
            postsDO.setAuditState(basePosts.getAuditState().getValue());
        }
        postsDO.setId(basePosts.getId());

        postsDAO.update(postsDO);
    }
}
