package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.Relationship;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 增加电催记录
 * @Date 2018/10/8
 */
@Data
public class CaseFollowupRecordAddTelRequest {

    @ApiModelProperty("案件id")
    @NotNull(message = "{id.is.required}")
    private Long caseId;

    @ApiModelProperty("催收对象")
    private Relationship relationship;

    @ApiModelProperty(value = "姓名")
    private String targetName;

    @ApiModelProperty(value = "联系电话")
    private String targetPhone;

    @ApiModelProperty(value = "客观码id")
    private Long objectiveId;

    @ApiModelProperty(value = "修饰码id")
    private Long modifierId;

    @ApiModelProperty("下次跟进时间")
    private Date checkTime;

    @ApiModelProperty("催记描述")
    private String followContent;

    @ApiModelProperty("通话id")
    private String callId;

}
