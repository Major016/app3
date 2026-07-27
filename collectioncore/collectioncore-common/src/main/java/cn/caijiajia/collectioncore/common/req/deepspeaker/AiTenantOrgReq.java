package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件名：AiTenantOrgReq
 * 创建日期：2025/11/06
 * 作者：sukailiang
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiTenantOrgReq", description = "租户组织查询请求体")
public class AiTenantOrgReq {

    @ApiModelProperty("租户列表")
    private List<String> tenantList;

}
