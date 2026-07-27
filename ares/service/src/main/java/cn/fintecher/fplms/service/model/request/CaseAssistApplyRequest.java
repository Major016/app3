package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.AddressType;
import cn.fintecher.fplms.common.enums.AssistType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-10-09 11:36
 * @Description: 协催申请
 */

@Data
public class CaseAssistApplyRequest extends CaseApplyRecordCommonRequest {

    @ApiModelProperty("协催类型")
    private AssistType assistType;

    @ApiModelProperty("地址类型")
    private AddressType addressType;

    @ApiModelProperty("详细地址")
    private String addressDetail;

    @ApiModelProperty("区域")
    private Long areaId;

    @ApiModelProperty("协催结束时间")
    private Date visitEndDate;

    @ApiModelProperty("客户地址Id")
    private Long personalAddressId;

}
