package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Author tzl
 * @Date 2021/7/29 14:31
 * @Desc
 */
@Data
public class PlcFollowupIncomingRequest {
    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("联系人姓名")
    private String contName;

    @ApiModelProperty("联系电话")
    private String targetPhone;

    @ApiModelProperty("电话码")
    private String phoneCode;

    @ApiModelProperty("催记描述")
    private String followContent;


}
