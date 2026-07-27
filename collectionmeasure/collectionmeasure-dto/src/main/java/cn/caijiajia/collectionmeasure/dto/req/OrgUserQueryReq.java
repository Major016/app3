package cn.caijiajia.collectionmeasure.dto.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 组织范围用户集合请求
 * 根据 userName/tenantCode + 标志位返回组织范围的用户名集合
 * @author wukaiho
 * description: OrgUserQueryReq
 */
@Data
public class OrgUserQueryReq {
    @NotBlank
    private String userName;

    @NotBlank
    private String tenantCode;

    // 可选：是否把“本人所在机构树”也算入（默认 true）
    private Boolean includeCurrentDept = true;
    // 可选：是否把“作为机构负责人所负责的机构树”算入（默认 true）
    private Boolean includeOwnerDept = true;
    // 可选：管理员是否拓展到全机构
    private Boolean includeAdminScope = true;
}
