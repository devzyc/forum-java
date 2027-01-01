package pub.developers.forum.api.request.article;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArticleSaveArticleRequest implements Serializable {

    private Long id;

    private String title;

    private String htmlContent;

    /**
     * 帖子图片图床 URL 列表（七牛云上传后返回的 URL），数组顺序即展示顺序，第一张为封面；
     * 0~9 张，可不传或传空数组（无图帖子）；单张也以长度为 1 的数组传入，不再拼进 htmlContent
     */
    private List<String> images;

    /**
     * 腾讯云 COS 视频对象 Key（如 videos/xxx.mp4），可不传（无视频帖子）
     */
    private String videoKey;

    /**
     * @deprecated 论坛时代的帖子封面图，图文分离改造后已废弃：保存接口不再读取该字段，
     * 列表/详情也不再下发；字段保留仅为兼容存量契约，后续如需启用可复用
     */
    @Deprecated
    private String postAvatar;

    private Set<Long> tagIds;

    /**
     * 用户新敲的文字标签（不在已有标签列表里的），后端按名复用或自动创建后与 tagIds 合并
     */
    private Set<String> tagNames;

}
