package cn.caijiajia.aresplus.dto.resp.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 创建审批
 *
 * @author shijianpeng
 */
@Data
public class ApprovalCreateResp implements Serializable {
    private static final long serialVersionUID = 8824566588111782829L;
    @ApiModelProperty(notes = "申请号")
    private String applyNo;
}
