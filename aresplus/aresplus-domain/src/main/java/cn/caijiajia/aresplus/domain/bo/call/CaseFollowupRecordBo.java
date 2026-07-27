package cn.caijiajia.aresplus.domain.bo.call;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 电话流水查询响应
 *
 * @author shijianpeng
 */
@Data
public class CaseFollowupRecordBo {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("电话流水id")
    private String callId;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("操作时间")
    private Date operatorTime;
    @ApiModelProperty("呼叫类型")
    private Integer callType;
    @ApiModelProperty("联系人姓名")
    private String contName;
    @ApiModelProperty("社会关系")
    private String relationShip;
    @ApiModelProperty("电话号码")
    private String targetPhone;
    @ApiModelProperty("电话码")
    private String phoneCode;
    @ApiModelProperty("催记")
    private String followContent;
    @ApiModelProperty("操作人姓名")
    private String operatorRealName;
}
