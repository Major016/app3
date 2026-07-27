package cn.caijiajia.collectioncore.common.resp.cycle;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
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

    @ApiModelProperty("坐席类型")
    private String staffType;

    @ApiModelProperty("手机供应商")
    private String mobileSupplier;

    @ApiModelProperty("手机账号")
    private String mobileAccount;

    @ApiModelProperty("手机号码")
    private String mobileNumber;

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

    @ApiModelProperty("经办O系统userId")
    private String userUid;
}
