package cn.fintecher.fplms.service.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 停催记录
 *
 * @author shijianpeng
 */
@Data
public class CaseStopRecordModel implements Serializable {
    private static final long serialVersionUID = -7561380931752803188L;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "停催到期日")
    @JSONField(format = "yyyy-MM-dd")
    private Date stopExpireDate;
    @ApiModelProperty(value = "停催原因")
    private String applyReason;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "停催号码")
    private String pausePhone;
    @ApiModelProperty(value = "社会关系")
    private String socialRelation;
}
