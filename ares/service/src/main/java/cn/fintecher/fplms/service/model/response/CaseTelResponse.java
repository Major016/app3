package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.PhoneStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 *  @author
 */
@Data
public class CaseTelResponse {

    @ApiModelProperty(value = "案件ID")
    private Long caseId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty("催收对象 与客户关系")
    private String relationship;

    @ApiModelProperty(value = "姓名")
    private String targetName;

    @ApiModelProperty(value = "联系电话")
    private String targetPhone;

    @ApiModelProperty(value = "电话状态/电话码")
    private PhoneStatus phoneStatus;

    @ApiModelProperty(value = "电话码时间")
    private Date phoneStatusDate;

    @ApiModelProperty(value = "行动备注")
    private String remark;
}
