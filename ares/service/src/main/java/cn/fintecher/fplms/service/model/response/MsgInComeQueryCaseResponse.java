package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.RuleCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

@Data
public class MsgInComeQueryCaseResponse {

    @ApiModelProperty(notes = "催收方式")
    @Enumerated(EnumType.STRING)
    private RuleCategory ruleCategory;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    private Date updatedAt;

    @ApiModelProperty("协催人员ID")
    private Long assistCollectorId;

    @ApiModelProperty("普通催收员ID")
    private Long currentCollectorId;

    @ApiModelProperty("客户号")
    private String caseNumber;
}
