package cn.caijiajia.themis.dto.req.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * SysLoginReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysLoginReq", description = "登录请求")
@Data
public class SysLoginReq implements Serializable {
    private static final long serialVersionUID = -8359775063080049856L;
    @ApiModelProperty(value = "登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码", required = true)
    private String loginWay = "FACE_OR_PASSWORD";

    // 账密登录
    @ApiModelProperty(value = "用户名")
    private String userName;
    @ApiModelProperty(value = "密码")
    private String password;
    @ApiModelProperty("验证码Id")
    private String codeId;
    @ApiModelProperty("验证码")
    private String code;

    // 人脸登录
    @ApiModelProperty(value = "人脸登录参数")
    private SysFaceLoginReq faceLogin;

}
