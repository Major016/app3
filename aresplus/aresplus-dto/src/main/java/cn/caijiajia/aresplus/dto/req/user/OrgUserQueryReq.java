package cn.caijiajia.aresplus.dto.req.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class OrgUserQueryReq {
    @NotBlank
    private String userName;

    // 可选：是否把“本人所在机构树”也算入（默认 true）
    private Boolean includeCurrentDept = true;
}
