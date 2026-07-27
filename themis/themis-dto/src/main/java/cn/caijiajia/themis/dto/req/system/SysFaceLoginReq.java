package cn.caijiajia.themis.dto.req.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * SysFaceLoginReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysFaceLoginReq", description = "登录人脸请求")
@Data
public class SysFaceLoginReq implements Serializable {
    private static final long serialVersionUID = 5909870230339383405L;
    @ApiModelProperty(value = "人脸核身结果的返回码，0 表示人脸核身成功，其他错误码表示失败。", required = true)
    private String code;
    @ApiModelProperty(value = "订单号 ，由合作方上传，每次唯一，此信息为本次人脸核身上传的信息。", required = true)
    private String orderNo;
    @ApiModelProperty(value = "本次请求返回的唯一标识，此信息为本次人脸核身上传的信息。", required = true)
    private String h5faceId;
    @ApiModelProperty(value = "对 URL 参数 App ID、orderNo 和 SIGN ticket、code 的大写签名。", required = true)
    private String newSign;
}
