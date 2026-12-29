package pub.developers.forum.app.transfer;

import pub.developers.forum.api.vo.PostsVO;
import pub.developers.forum.api.vo.SolutionVO;
import pub.developers.forum.api.vo.TagVO;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Comment;
import pub.developers.forum.domain.entity.Posts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/20
 * @desc
 **/
public class PostsTransfer {

    public static List<PostsVO> toPostsVOs(List<Posts> postsList, List<Comment> comments) {
        List<PostsVO> res = new ArrayList<>();

        SafesUtil.ofList(postsList).forEach(posts -> {
            SolutionVO solution = null;
            for (Comment comment : comments) {
                if (comment.getId().equals(posts.getSolutionId())) {
                    solution = SolutionVO.builder()
                            .content(comment.getContent())
                            .id(comment.getId())
                            .build();
                }
            }

            PostsVO postsVO = PostsVO.builder()
                    .authorAvatar(posts.getAuthor().getAvatar())
                    .authorId(posts.getAuthor().getId())
                    .authorNickname(posts.getAuthor().getNickname())
                    .comments(posts.getComments())
                    .createAt(posts.getCreateAt())
                    .id(posts.getId())
                    .introduction(posts.getHtmlContent())
                    // 无图恒为空数组下发，前端无需判空；postAvatar 已废弃不再下发
                    .images(posts.getImages() != null ? posts.getImages() : Collections.emptyList())
                    .marrow(posts.getMarrow())
                    .official(posts.getOfficial())
                    .tags(SafesUtil.ofSet(posts.getTags()).stream().map(tag -> {
                        return TagVO.builder()
                                .id(tag.getId())
                                .name(tag.getName())
                                .build();
                    }).collect(Collectors.toList()))
                    .title(posts.getTitle())
                    .top(posts.getTop())
                    .viewCount(posts.getViews())
                    .likeCount(posts.getLikeCount())
                    .solution(solution)
                    .build();

            res.add(postsVO);
        });

        return res;
    }
}
