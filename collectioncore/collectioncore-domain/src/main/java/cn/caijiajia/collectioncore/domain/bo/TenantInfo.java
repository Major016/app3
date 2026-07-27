package cn.caijiajia.collectioncore.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * 资源树信息
 * @author liuxiang2640
 * @date 2024/4/28
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantInfo {

    @ApiModelProperty("租户code")
    private String tenantCode;

    @ApiModelProperty("租户描述")
    private String tenantDesc;
}
