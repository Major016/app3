package cn.caijiajia.collectionmeasure.application.job.perform.config;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 身份管理平台数据资源配置
 * @author sukailiang
 * @date 2025/08/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TenantInfoConfigDTO {
    /**
     * 租户code
     */
    @ApiModelProperty(value = "租户code")
    private String tenantCode;

    /**
     * 租户名称
     */
    @ApiModelProperty(value = "租户名称")
    private String tenantName;

    /**
     * bpm流程key
     */
    @ApiModelProperty(value = "bpm流程key")
    private List<String> bpmKeys;

}
