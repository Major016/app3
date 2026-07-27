package cn.caijiajia.collectioncore.config.configuration;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 奥创租户密钥配置
 *
 * @author sukailiang
 * @date 2025/06/13 3:50 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcTenantSecretConf {
    /**
     * 租户
     */
    @ApiModelProperty(value = "租户")
    private String tenantId;

    /**
     * 密钥
     */
    @ApiModelProperty(value = "密钥")
    private String appSecret;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String accountName;

}
