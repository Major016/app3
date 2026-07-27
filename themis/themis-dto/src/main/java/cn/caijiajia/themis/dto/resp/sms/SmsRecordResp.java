package cn.caijiajia.themis.dto.resp.sms;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * SmsRecordResp
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/9
 */
@Data
@ApiModel(value = "SmsRecordResp", description = "短信查询响应实体")
public class SmsRecordResp {
    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("流水号")
    private String bizNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("客户姓名")
    private String cusNam;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("短信类型")
    private String smsType;

    @ApiModelProperty("短信状态")
    private String smsStatus;

    @ApiModelProperty("短信内容")
    private String smsContent;

    @ApiModelProperty("发送时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date sendAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("模板号")
    private String templateCode;
}
