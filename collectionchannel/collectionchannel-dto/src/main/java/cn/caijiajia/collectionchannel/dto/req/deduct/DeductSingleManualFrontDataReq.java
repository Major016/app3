package cn.caijiajia.collectionchannel.dto.req.deduct;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 人工单个用户扣款-前置数据查询请求
 *
 * @author shijianpeng
 */
@ApiModel("人工单个用户扣款-前置数据查询请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductSingleManualFrontDataReq extends DeductSingleManualTrialReq {
    private static final long serialVersionUID = -3340469058344973706L;
    @ApiModelProperty("O系统用户名")
    private String oSystemUserName;
    @ApiModelProperty("扣款次数限制")
    private Integer deductNumberLimit;
    @ApiModelProperty("扣款类型")
    private String deductType;
}