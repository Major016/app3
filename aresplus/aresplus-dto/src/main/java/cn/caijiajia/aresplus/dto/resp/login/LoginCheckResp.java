package cn.caijiajia.aresplus.dto.resp.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * LoginCheckResp
 *
 * @author shijianpeng
 */
@Data
public class LoginCheckResp implements Serializable {
    private static final long serialVersionUID = -2942264658416258819L;
    @ApiModelProperty(value = "登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码", required = true)
    private String loginWay;

    // 仅人脸登录时返回
    @ApiModelProperty(value = "(仅人脸登录时返回)姓名")
    private String realName;
    @ApiModelProperty(value = "(仅人脸登录时返回)是否协议签署过：YES-是,NO-否")
    private String contractSign;
    @ApiModelProperty(value = "(仅人脸登录时返回)是否存在有效期内的人脸照片：YES-是,NO-否")
    private String hasEffectiveFacePhoto;
}
