package pub.developers.forum.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Article extends BasePosts {

    /**
     * @deprecated 论坛时代的帖子封面图，图文分离改造后已废弃：保存不再写入、查询不再下发，
     * 字段与存量数据保留不删，以备后续复用
     */
    @Deprecated
    private String postAvatar;

    private Boolean official;

    private Boolean top;

    private Long sort;

    private Boolean marrow;

    public Article copy() {
        Article article = new Article();
        BeanUtils.copyProperties(this, article);

        return article;
    }

}
