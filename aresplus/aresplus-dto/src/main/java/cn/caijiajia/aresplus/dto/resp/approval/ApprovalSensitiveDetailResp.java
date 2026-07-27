package cn.caijiajia.aresplus.dto.resp.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 审批申请敏感信息
 *
 * @author shijianpneg
 */
@Data
public class ApprovalSensitiveDetailResp implements Serializable {
    private static final long serialVersionUID = -6257680809481340675L;
    @ApiModelProperty(value = "申请号")
    private String applyNo;
    @ApiModelProperty(value = "申请敏感数据[Json]")
    private String sensitiveData;
}
