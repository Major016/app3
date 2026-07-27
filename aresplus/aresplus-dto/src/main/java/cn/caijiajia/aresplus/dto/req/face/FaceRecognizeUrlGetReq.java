package cn.caijiajia.aresplus.dto.req.face;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * FaceRecognizeUrlGetReq
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeUrlGetReq implements Serializable {
    private static final long serialVersionUID = 5650867354042953787L;
    @ApiModelProperty(value = "用户名", required = true)
    @NotBlank(message = "用户名必填")
    private String userName;
    @ApiModelProperty(value = "回调Url", required = true)
    @NotBlank(message = "回调Url必填")
    private String callbackUrl;
    // 协议
    @ApiModelProperty(value = "是否同意签署人脸协议：YES-是,NO-否")
    private String agreeSign;
    @ApiModelProperty(value = "身份证号")
    private String idCard;
    @ApiModelProperty(value = "场景", hidden = true)
    private String scene;
    @ApiModelProperty(value = "系统", hidden = true)
    private String system;
}