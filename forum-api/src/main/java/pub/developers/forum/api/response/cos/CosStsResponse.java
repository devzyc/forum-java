package pub.developers.forum.api.response.cos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * COS STS 临时上传凭证
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CosStsResponse {

    private String tmpSecretId;
    private String tmpSecretKey;
    private String sessionToken;
    private Long expiredTime;
    private String bucket;
    private String region;
    private String keyPrefix;
}
