package pub.developers.forum.api.service;

import pub.developers.forum.api.model.PageRequestModel;
import pub.developers.forum.api.model.PageResponseModel;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.AdminBooleanRequest;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.request.user.*;
import pub.developers.forum.api.response.user.UserInfoResponse;
import pub.developers.forum.api.response.user.UserOptLogPageResponse;
import pub.developers.forum.api.response.user.UserPageResponse;
import org.springframework.web.multipart.MultipartFile;
/**
 * @author Qiangqiang.Bian
 * @create 20/7/30
 * @desc
 **/
public interface UserApiService {

    ResultModel enable(Long uid);

    ResultModel disable(Long uid);

    ResultModel follow(Long followed);

    ResultModel cancelFollow(Long followed);

    /**
     * 指定用户的关注列表滚动分页（offset + limit；sort 可选 time/name/active，默认 time）
     */
    ResultModel<ScrollPageResponseModel<UserPageResponse>> pageFollower(Long uid, ScrollPageRequest request, String sort, String order);

    /**
     * 指定用户的粉丝列表滚动分页（offset + limit）
     */
    ResultModel<ScrollPageResponseModel<UserPageResponse>> pageFans(Long uid, ScrollPageRequest request);

    ResultModel<Boolean> hasFollow(Long followed);

    ResultModel<UserInfoResponse> info(String token);

    ResultModel<UserInfoResponse> info(Long uid);

    /**
     * 当前登录用户详情（从登录上下文取，不依赖入参 token）
     */
    ResultModel<UserInfoResponse> current();

    ResultModel<String> register(UserRegisterRequest request);

    ResultModel<String> emailLogin(UserEmailLoginRequest request);

    ResultModel logout(UserTokenLogoutRequest request);

    /**
     * 修改用户资料（nickname/email/signature 均可选，增量更新，只传需要改的字段即可）
     */
    ResultModel updateInfo(UserUpdateInfoRequest request);

    ResultModel updateAvatar(String avatarUrl);

    ResultModel updatePwd(UserUpdatePwdRequest request);

    ResultModel<PageResponseModel<UserPageResponse>> adminPage(PageRequestModel<UserAdminPageRequest> pageRequestModel);

    ResultModel<PageResponseModel<UserPageResponse>> pageActive(PageRequestModel pageRequestModel);

    ResultModel<PageResponseModel<UserOptLogPageResponse>> pageOptLog(PageRequestModel<UserOptLogPageRequest> pageRequestModel);

    ResultModel updateRole(AdminBooleanRequest booleanRequest);
}
