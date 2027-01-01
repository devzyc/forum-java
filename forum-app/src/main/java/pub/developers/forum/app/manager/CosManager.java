package pub.developers.forum.app.manager;

import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sts.v20180813.StsClient;
import com.tencentcloudapi.sts.v20180813.models.Credentials;
import com.tencentcloudapi.sts.v20180813.models.GetFederationTokenRequest;
import com.tencentcloudapi.sts.v20180813.models.GetFederationTokenResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pub.developers.forum.api.response.cos.CosStsResponse;
import pub.developers.forum.app.support.IsLogin;
import pub.developers.forum.common.enums.ErrorCodeEn;
import pub.developers.forum.common.exception.BizException;

/**
 * 腾讯云 COS 临时密钥管理
 * <p>
 * 仅限登录用户获取，签发范围只允许往 videos/* 上传，有效期 30 分钟。
 */
@Slf4j
@Component
public class CosManager {

    @Value("${custom-config.cos.secret-id}")
    private String secretId;

    @Value("${custom-config.cos.secret-key}")
    private String secretKey;

    private static final String BUCKET = "zyc-1484752607";
    private static final String REGION = "ap-chengdu";
    private static final String APPID = "1484752607";

    private static final String PLAY_URL_BASE_URL = "https://v.zycforum.xyz/";

    @IsLogin
    public CosStsResponse getSts() {
        try {
            Credential cred = new Credential(secretId, secretKey);

            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("sts.tencentcloudapi.com");

            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);

            StsClient client = new StsClient(cred, "ap-guangzhou", clientProfile);

            GetFederationTokenRequest req = new GetFederationTokenRequest();
            req.setName("zyc-cos-upload");
            req.setDurationSeconds(1800L);

            // 只允许往 bucket/videos/* 路径上传
            String policy = "{" +
                    "  \"version\": \"2.0\"," +
                    "  \"statement\": [{" +
                    "    \"effect\": \"allow\"," +
                    "    \"action\": [" +
                    "      \"cos:PutObject\"," +
                    "      \"cos:PostObject\"," +
                    "      \"cos:InitiateMultipartUpload\"," +
                    "      \"cos:UploadPart\"," +
                    "      \"cos:CompleteMultipartUpload\"," +
                    "      \"cos:AbortMultipartUpload\"," +
                    "      \"cos:ListParts\"" +
                    "    ]," +
                    "    \"resource\": [" +
                    "      \"qcs::cos:" + REGION + ":uid/" + APPID + ":" + BUCKET + "/videos/*\"" +
                    "    ]" +
                    "  }]" +
                    "}";
            req.setPolicy(policy);

            GetFederationTokenResponse resp = client.GetFederationToken(req);
            Credentials c = resp.getCredentials();

            return CosStsResponse.builder()
                    .tmpSecretId(c.getTmpSecretId())
                    .tmpSecretKey(c.getTmpSecretKey())
                    .sessionToken(c.getToken())
                    .expiredTime(resp.getExpiredTime())
                    .bucket(BUCKET)
                    .region(REGION)
                    .keyPrefix("videos/")
                    .build();
        } catch (Exception e) {
            log.error("COS STS 临时密钥签发失败", e);
            throw new BizException(ErrorCodeEn.COS_STS_ISSUE_FAIL.getCode(),
                    ErrorCodeEn.COS_STS_ISSUE_FAIL.getMessage() + "：" + e.getMessage());
        }
    }

    /**
     * 生成视频播放地址：直接拼接境外 CDN 加速域名，无签名、无过期时间，纯本地字符串拼接。
     * videoKey 为空时返回空字符串，不影响纯图文帖。
     */
    public String buildPlayUrl(String videoKey) {
        if (videoKey == null || videoKey.trim().isEmpty()) {
            return "";
        }
        String key = videoKey.trim();
        while (key.startsWith("/")) {
            key = key.substring(1);
        }
        return PLAY_URL_BASE_URL + key;
    }
}
