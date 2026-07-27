package cn.caijiajia.aresplus.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantVo {

    @ApiModelProperty(value = "租户编号")
    private String tenantCode;
    @ApiModelProperty(value = "租户名字")
    private String tenantName;
    @ApiModelProperty(value = "租户是否选中")
    private Boolean selected;
}
