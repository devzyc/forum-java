package pub.developers.forum.domain.service;

import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.entity.Search;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/2
 * @desc
 **/
public interface SearchService {

    void deleteByPostsId(Long postsId);

    void save(Search search);

    /**
     * 帖子搜索滚动分页（offset + limit，count 跳过）
     */
    PageResult<Posts> pagePostsByOffset(Integer offset, Integer limit, String keyword);

}
