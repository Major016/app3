package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:45
 * @Description:
 */
@Data
public class LoginRequest {
    @ApiModelProperty(value = "登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码", required = true)
    private String loginWay = "FACE_OR_PASSWORD";
    @ApiModelProperty("租户Code")
    private String tenantCode;

    // 账号密码登录
    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("密码")
    private String password;
    private String deviceType;
    @ApiModelProperty("验证码Id")
    private String codeId;
    @ApiModelProperty("验证码")
    private String code;

    // 人脸登录
    @ApiModelProperty(value = "人脸登录参数", required = false)
    private SysFaceLoginReq faceLogin;

    // 考试
    @ApiModelProperty("是否不参加考试：Y-是")
    private String skipExam;
}
