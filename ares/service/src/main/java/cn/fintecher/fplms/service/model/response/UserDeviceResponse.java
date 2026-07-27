package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DeviceType;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-09-28 11:52
 * @Description:
 */
public class UserDeviceResponse {

    @ApiModelProperty("公司Code码")
    private String companyCode;

    @ApiModelProperty(notes = "设备编号")
    private String deviceCode;

    @ApiModelProperty(notes = "设备类型:移动端、PC端")
    private DeviceType deviceType;

    @ApiModelProperty(notes = "设备名称")
    private String deviceName;

    @ApiModelProperty(notes = "是否开启设备验证：是、否")
    private CommonState deviceValidate;

    @ApiModelProperty(notes = "设备状态：启用、停用")
    private CommonState deviceStatus;

}
