package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 案件申请历史纪录 包含待审批
 * @Date 2018/10/13
 */
@Data
public class CaseApplyHistoryResponse implements Comparable<CaseApplyHistoryResponse>{

    @ApiModelProperty(value = "申请ID")
    private Long applyId;

    @ApiModelProperty("申请类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty("申请人姓名")
    private String applyRealName;

    @ApiModelProperty("申请时间")
    private Date applyTime;

    @ApiModelProperty("申请说明")
    private String applyDescription;

    @ApiModelProperty("审核状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty("审批人姓名")
    private String approvalRealName;

    @ApiModelProperty(notes = "审批时间")
    private Date approvalTime;

    @ApiModelProperty(notes = "审批意见")
    private String approvalOpinion;

    @Override
    public int compareTo(CaseApplyHistoryResponse o) {
        return Long.signum(o.getApplyId());
    }
}
