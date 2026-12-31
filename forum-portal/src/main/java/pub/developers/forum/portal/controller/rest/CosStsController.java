package pub.developers.forum.portal.controller.rest;

import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sts.v20180813.StsClient;
import com.tencentcloudapi.sts.v20180813.models.Credentials;
import com.tencentcloudapi.sts.v20180813.models.GetFederationTokenRequest;
import com.tencentcloudapi.sts.v20180813.models.GetFederationTokenResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 腾讯云 COS 临时密钥接口
 * <p>
 * 小程序上传视频/图片前先调本接口获取 STS 临时凭证，避免将永久 SecretKey 写入小程序端。
 * 签发范围仅限 zyc-1484752607/videos/*，有效期 30 分钟。
 */
@Slf4j
@RestController
@RequestMapping("/api/cos")
public class CosStsController {

    @Value("${custom-config.cos.secret-id}")
    private String secretId;

    @Value("${custom-config.cos.secret-key}")
    private String secretKey;

    private static final String BUCKET = "zyc-1484752607";
    private static final String REGION = "ap-chengdu";
    private static final String APPID = "1484752607";

    @RequestMapping(value = "/sts", method = {RequestMethod.GET, RequestMethod.POST})
    public Map<String, Object> getSts() {
        Map<String, Object> result = new HashMap<>();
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

            Map<String, Object> data = new HashMap<>();
            data.put("tmpSecretId", c.getTmpSecretId());
            data.put("tmpSecretKey", c.getTmpSecretKey());
            data.put("sessionToken", c.getToken());
            data.put("expiredTime", resp.getExpiredTime());
            data.put("bucket", BUCKET);
            data.put("region", REGION);
            data.put("keyPrefix", "videos/");

            result.put("code", 0);
            result.put("data", data);
        } catch (Exception e) {
            log.error("COS STS 临时密钥签发失败", e);
            result.put("code", 500);
            result.put("msg", e.getMessage());
        }
        return result;
    }
}
