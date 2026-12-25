package pub.developers.forum.infrastructure;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Sets;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.common.enums.ErrorCodeEn;
import pub.developers.forum.common.exception.BizException;
import pub.developers.forum.common.model.PageRequest;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.entity.Tag;
import pub.developers.forum.domain.repository.TagRepository;
import pub.developers.forum.infrastructure.dal.dao.*;
import pub.developers.forum.infrastructure.dal.dataobject.TagDO;
import pub.developers.forum.infrastructure.dal.dataobject.TagPostsMappingDO;
import pub.developers.forum.infrastructure.transfer.TagTransfer;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/8/3
 * @desc
 **/
@Repository
public class TagRepositoryImpl extends AbstractPostsRepository implements TagRepository {

    @Override
    public void save(Tag tag) {
        TagDO tagDO = TagTransfer.toTagDO(tag);

        try {
            tagDAO.insert(tagDO);
            tag.setId(tagDO.getId());
        } catch (DuplicateKeyException e) {
            throw new BizException(ErrorCodeEn.TAG_IS_EXIST);
        }
    }

    @Override
    public List<Tag> query(Tag tag) {
        return TagTransfer.toTags(tagDAO.query(TagTransfer.toTagDO(tag)));
    }

    @Override
    public Tag get(Long id) {
        return TagTransfer.toTag(tagDAO.get(id));
    }

    @Override
    public void update(Tag tag) {
        TagDO tagDO = TagDO.builder()
                .description(tag.getDescription())
                .groupName(tag.getGroupName())
                .name(tag.getName())
                .creatorId(tag.getCreatorId())
                .refCount(tag.getRefCount())
                .build();
        tagDO.setId(tag.getId());

        tagDAO.update(tagDO);
    }

    @Override
    public List<Tag> queryByIds(Set<Long> ids) {
        return TagTransfer.toTags(tagDAO.queryInIds(ids));
    }

    @Override
    public void deletePostsMapping(Long articleId) {
        List<TagPostsMappingDO> tagPostsMappingDOS = tagPostsMappingDAO.queryInPostsIds(Sets.newHashSet(articleId));
        Set<Long> tagIds = SafesUtil.ofList(tagPostsMappingDOS).stream().map(TagPostsMappingDO::getTagId).collect(Collectors.toSet());
        if (!ObjectUtils.isEmpty(tagIds)) {
            tagDAO.decreaseRefCount(tagIds);
        }
        tagPostsMappingDAO.deleteByPostsId(articleId);
    }

    @Override
    public void increaseRefCount(Set<Long> ids) {
        tagDAO.increaseRefCount(ids);
    }

    @Override
    public void decreaseRefCount(Set<Long> ids) {
        tagDAO.decreaseRefCount(ids);
    }

    @Override
    public PageResult<Posts> pagePostsByOffset(Integer offset, Integer limit, Long tagId) {
        return pagePostsByTagIdsByOffset(offset, limit, Sets.newHashSet(tagId));
    }

    @Override
    public PageResult<Posts> pagePostsByTagIdsByOffset(Integer offset, Integer limit, Set<Long> tagIds) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);
        List<TagPostsMappingDO> tagPostsMappingDOS = tagPostsMappingDAO.queryInTagIds(tagIds);

        // LinkedHashSet：去重同时保留 create_at DESC 排序，HashSet 会打乱分页顺序
        Set<Long> postsIds = new LinkedHashSet<>();
        SafesUtil.ofList(tagPostsMappingDOS).forEach(tagPostsMappingDO -> postsIds.add(tagPostsMappingDO.getPostsId()));

        return basePagePostsByOffset(new ArrayList<>(postsIds));
    }

    @Override
    public PageResult<Tag> page(PageRequest<Tag> pageRequest) {
        PageHelper.startPage(pageRequest.getPageNo(), pageRequest.getPageSize());

        Tag tag = pageRequest.getFilter();
        List<TagDO> tagDOList = tagDAO.query(TagDO.builder()
                .name(tag.getName())
                .groupName(tag.getGroupName())
                .description(tag.getDescription())
                .build());

        PageInfo<TagDO> pageInfo = new PageInfo<>(tagDOList);
        if (ObjectUtils.isEmpty(tagDOList)) {
            return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), new ArrayList<>());
        }

        return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), TagTransfer.toTags(tagDOList));
    }

    @Override
    public void delete(Long id) {
        tagDAO.softDelete(id);
    }
}
