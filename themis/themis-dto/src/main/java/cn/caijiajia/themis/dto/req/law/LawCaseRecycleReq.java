package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 案件回收操作请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "案件回收操作请求")
public class LawCaseRecycleReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = 5423093256234334386L;
    @ApiModelProperty("回收备注")
    private String recycleRemark;
    @ApiModelProperty("是否剔除:0否 1是")
    @NotNull(message = "是否剔除必传")
    private Integer recycleEliminate;
}
