package cn.caijiajia.aresplus.dto.resp.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 更新审批
 *
 * @author shijianpeng
 */
@Data
public class ApprovalUpdateResp {
    @ApiModelProperty(notes = "申请号")
    private String applyNo;
}