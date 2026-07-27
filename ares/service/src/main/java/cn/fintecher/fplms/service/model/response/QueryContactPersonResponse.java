package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QueryContactPersonResponse {

    @ApiModelProperty("联系人id")
    private Long id;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("客户号")
    private String caseNumber ;

    @ApiModelProperty(value = "号码关系：本人、紧急联系人、一般联系人")
    private String contactRelation;

    @ApiModelProperty(value = "联系人信息值")
    private String contValue;

    @ApiModelProperty(value = "停催类型")
    private String pauseType;

    @ApiModelProperty(value = "停催到期时间")
    private String pauseDueDate;

    @ApiModelProperty(value = "是否存在停催号码")
    private boolean exist;

}
