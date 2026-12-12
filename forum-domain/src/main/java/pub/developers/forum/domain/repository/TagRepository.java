package pub.developers.forum.domain.repository;

import pub.developers.forum.common.enums.AuditStateEn;
import pub.developers.forum.common.model.PageRequest;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.entity.Tag;

import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/7/31
 * @desc
 **/
public interface TagRepository {

    void save(Tag tag);

    List<Tag> query(Tag tag);

    List<Tag> queryByIds(Set<Long> ids);

    List<Tag> queryByState(AuditStateEn auditState);

    void deletePostsMapping(Long articleId);

    void increaseRefCount(Set<Long> ids);

    void decreaseRefCount(Set<Long> ids);

    Tag getByNameAndState(String name, AuditStateEn pass);

    /**
     * 标签下帖子滚动分页（offset + limit，count 跳过）
     */
    PageResult<Posts> pagePostsByOffset(Integer offset, Integer limit, Long tagId);

    /**
     * 多标签下帖子滚动分页（offset + limit，count 跳过）
     */
    PageResult<Posts> pagePostsByTagIdsByOffset(Integer offset, Integer limit, Set<Long> tagIds);

    PageResult<Tag> page(PageRequest<Tag> tagPageRequest);

    Tag get(Long id);

    void update(Tag tag);

    void delete(Long id);
}
