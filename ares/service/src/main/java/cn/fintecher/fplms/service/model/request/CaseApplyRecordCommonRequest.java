package cn.fintecher.fplms.service.model.request;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 申请公共类
 * @Date 2018/10/10
 */

@Data
public class CaseApplyRecordCommonRequest {

    @ApiModelProperty(value = "申请号")
    private String applyNo;

    @ApiModelProperty(value = "申请类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "申请大类，1案件，2标签，3队列，4策略,5短信模板")
    private String applyCategoryType;

    @ApiModelProperty("ID集合，主ID，传入")
    private List<Long> caseIds;

    @ApiModelProperty(value = "案件Id", hidden = true)
    private Long caseId;

    @ApiModelProperty("申请说明")
    private String applyDescription;

    @ApiModelProperty(value = "申请号", hidden = true)
    private String caseNumber;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty(value = "0 未 1 确认")
    private Integer confirm;

    @ApiModelProperty(value = "留案操作日期", hidden = true)
    private Date leaveDate;

    @ApiModelProperty(value = "留案到期日期", hidden = true)
    private Date leaveDueDate;

    @ApiModelProperty(value = "停催到期日期", hidden = true)
    private Date pauseDueDate;

    @ApiModelProperty(value = "客户联系人ID")
    private Long casePersonalContractId;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "申请减免金额")
    private BigDecimal derateAmount;

    @ApiModelProperty(value = "显示关联id")
    private String relationId;
    @ApiModelProperty("bpm单号")
    private String bpmNo;
    @ApiModelProperty(value = "申请数据[Json]")
    private String data;


    public void valid() {

        if (Objects.isNull(this.caseIds) || this.caseIds.isEmpty()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "ID不能为空");
        }
    }
}
