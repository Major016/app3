package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ActionType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import javax.validation.constraints.Max;
import java.util.Date;
import java.util.List;

@Data
@Component
public class CasePauseActiveRequest {


    @ApiModelProperty(value = "停催类型")
    private String applyCategory;

    @ApiModelProperty(value = "案件编号")
    private String caseNumber;

    @ApiModelProperty(value = "案件编号")
    private List<String> caseNumberList;

    @ApiModelProperty(value = "联系人ID")
    private String contactId;

    @ApiModelProperty(value = "电话号码")
    private String phone;

    @ApiModelProperty(value = "停催天数")
    @Max(value = 365,message = "停催天数最大值为365")
    private Integer stopCollectionDays;

    @ApiModelProperty(value = "申请原因")
    private String applyReason;

    @ApiModelProperty(value = "申请原因")
    private List<String> applyReasonList;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "停催类型")
    private ActionType actionType;

    @ApiModelProperty(value = "停催到期")
    private Date stopExpireDate;

    @ApiModelProperty(value = "是否永久停催")
    private Boolean forever;

    @ApiModelProperty("文件Id密文")
    private String fileIdEn;
}
