package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/24 13:21
 */
@Data
public class MobileAccountResponse {
    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("坐席id")
    private String agentId;

    @ApiModelProperty("坐席工号")
    private String agentNo;

    @ApiModelProperty("员工用户名")
    private String staffUserName;

    @ApiModelProperty("员工姓名")
    private String staffRealName;

    @ApiModelProperty("员工用户名")
    private String staffNumber;

    @ApiModelProperty("手机供应商")
    private String mobileSupplier;

    @ApiModelProperty("手机账号")
    private String mobileAccount;

    @ApiModelProperty("卡槽1手机号")
    private String mobileNumber;

    @ApiModelProperty("卡槽2手机号")
    private String mobileNumber2;

    @ApiModelProperty("当前卡槽(1/2)")
    private Integer currentSimSlot;

    @ApiModelProperty("设备号")
    private String deviceId;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("催收方式")
    private String staffType;

    @ApiModelProperty("userUid")
    private String userUid;
}
