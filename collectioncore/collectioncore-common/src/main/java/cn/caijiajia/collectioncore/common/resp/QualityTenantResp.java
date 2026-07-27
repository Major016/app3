package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;


/**
 * 质检租户实体
 *
 * @author sukailiang
 * @date 2025/08/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityTenantResp", description = "质检租户实体")
public class QualityTenantResp {

    @ApiModelProperty("租户code")
    private String tenantCode;

    @ApiModelProperty("租户name")
    private String tenantName;

    @ApiModelProperty("bpm流程key")
    private Map<String, String> bpmKeys;
}
