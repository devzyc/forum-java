package pub.developers.forum.common.enums;

/**
 * @author Qiangqiang.Bian
 * @create 20/7/23
 * @desc
 **/
public enum ErrorCodeEn {
    /**
     *
     */
    SUCCESS(0, "成功"),
    SYSTEM_ERROR(9999, "系统异常"),
    CONFIG_DOMAIN_NOT_EMPTY(9998, "领域配置不可为空"),
    DATABASE_UUID_ERROR(9997, "数据库 uuid 插件异常"),
    DATABASE_NOW_ERROR(9996, "数据库 now date 插件异常"),
    PARAM_CHECK_ERROR(9995, "请求参数不能为空：{0}"),
    CHECK_ERROR_TOAST(9994, "{0}"),
    NO_PERMISSION(9993, "无操作权限"),
    REPEAT_OPERATION(9992, "重复操作"),
    OPERATION_DATA_NOT_EXIST(9991, "操作数据不存在"),

    // 0500~0750 common error
    COMMON_CACHE_KEY_EMPTY(8999, "缓存 key 不能为空"),

    COMMON_TOKEN_NO_PERMISSION(8996, "无操作权限"),
//    COMMON_START_TIME_AFTER_END(505, "开始时间不能大于结束时间"),

    DOMAIN_NOT_EXIST(7999, "不存在的领域类型"),
    DOMAIN_TYPE_NOT_EXIST(7998, "领域类型不存在"),

    USER_NOT_LOGIN(8998, "用户未登陆"),
    USER_NOT_EXIST(7996, "用户不存在"),
    // 原先使用 7992，与 USER_LOGIN_PWD_ERROR 重码，前端无法区分"邮箱已存在"与"密码错误"，故挪至本段空闲的 7986
    USER_REGISTER_EMAIL_IS_EXIST(7986, "注册邮箱已存在"),
    USER_LOGIN_PWD_ERROR(7992, "登录密码错误"),
    USER_OLD_PASSWORD_ERROR(7991, "旧密码错误"),
    USER_ROLE_NOT_EXIST(7990, "用户角色不存在"),
    USER_TOKEN_INVALID(7988, "token 无效"),
    USER_STATE_IS_DISABLE(7987, "用户已被禁用"),
    // 自关注拦截：不能关注自己的账号
    USER_SELF_FOLLOW_NOT_ALLOWED(7989, "不能关注自己"),

    CONTENT_TYPE_NOT_EXIST(7995, "不存在的内容类型"),
    POSTS_SAVE_FAIL(7994, "帖子保存失败"),
    POSTS_NOT_EXIST(7993, "帖子不存在"),
    // 自赞拦截：作者本人对自己的文章点赞，前端据此提示"不能给自己点赞"
    POSTS_SELF_LIKE_NOT_ALLOWED(7984, "不能给自己的文章点赞"),

    COMMENT_NOT_EXIST(1504, "评论不存在"),
    // 原先使用 1504，与 COMMENT_NOT_EXIST 重码，前端无法区分"评论不存在"与"评论归属帖子不匹配"，故挪至 1506
    COMMENT_POSTS_NOT_EXIST(1506, "评论帖子不存在"),
    COMMENT_CONTENT_TOO_LONG(1505, "评论内容过长，最多 1000 字"),
    // 自赞拦截：评论作者本人对自己的评论条目点赞，前端据此提示"不能给自己点赞"
    COMMENT_SELF_LIKE_NOT_ALLOWED(7983, "不能给自己的评论点赞"),

    // 标签段原先与用户段撞码（TAG_NOT_EXIST=7996、TAG_NOT_EMPTY=7997、TAG_IS_EXIST=7989），归位到本段空闲号 7980~7982；
    // TAG_NOT_MATCH_DOMAIN（原 7997）为无引用死枚举已删除
    TAG_NOT_EMPTY(7981, "标签不能为空"),
    TAG_NOT_EXIST(7980, "标签不存在"),
    TAG_IS_EXIST(7982, "标签已存在"),
    TAG_COUNT_EXCEED_LIMIT(7985, "标签数量超过上限，单篇文章最多 20 个"),

    MESSAGE_SYSTEM_MAIL_SEND_FAIL(6999, "系统邮件发送失败"),
    MESSAGE_DING_DING_SEND_RES_FAIL(6998, "发送钉钉群机器人消息返回失败"),
    MESSAGE_DING_DING_SEND_FAIL(6997, "发送钉钉群机器人消息异常"),
    MESSAGE_QIYE_WX_SEND_RES_FAIL(6996, "发送企业微信群机器人消息返回失败"),
    MESSAGE_QIYE_WX_SEND_FAIL(6995, "发送企业微信群机器人消息异常"),

    ARTICLE_NOT_EXIST(5998, "文章不存在"),
    // 图文分离：帖子图片最多 9 张（九宫格上限），0 张合法（纯文字帖）
    ARTICLE_IMAGE_COUNT_EXCEED(5997, "图片数量超过上限，单个帖子最多 9 张"),
    FILE_UPLOAD_FAIL(4998, "文件上传失败"),
    FILE_UPLOAD_NOT_SUPPORT_IMG_TYPE(4997, "不支持的图片类型"),
    COS_STS_ISSUE_FAIL(4996, "COS 临时凭证签发失败"),

    MESSAGE_NOT_EXIST(3999, "消息不存在"),

    CONFIG_NOT_EXIST(2999, "配置不存在"),
    ;


    private Integer code;
    private String message;

    ErrorCodeEn(Integer code, String message) {
        // code 即对外返回的业务错误码（四位语义码），不再叠加 8000_0000 偏移
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
