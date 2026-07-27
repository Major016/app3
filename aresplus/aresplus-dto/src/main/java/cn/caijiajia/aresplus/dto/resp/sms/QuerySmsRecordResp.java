package cn.caijiajia.aresplus.dto.resp.sms;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;
import java.util.List;

/**
 * QuerySmsRecordResp
 */
@Data
public class QuerySmsRecordResp {
    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("短信类型")
    private String smsType;

    @ApiModelProperty("sim卡手机号")
    private String simPhone;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("短信内容")
    private String smsContent;

    @ApiModelProperty("发送状态")
    private Integer smsStatus;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("手机号")
    private String phone;
}
