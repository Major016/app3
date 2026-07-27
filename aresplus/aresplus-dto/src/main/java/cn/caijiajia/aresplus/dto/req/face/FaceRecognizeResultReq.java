package cn.caijiajia.aresplus.dto.req.face;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * FaceRecognizeResultReq
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeResultReq implements Serializable {
    private static final long serialVersionUID = -3996111480505125169L;
    @ApiModelProperty(value = "人脸核身结果的返回码，0 表示人脸核身成功，其他错误码表示失败。")
    private String code;
    @ApiModelProperty(value = "订单号 ，由合作方上传，每次唯一，此信息为本次人脸核身上传的信息。", required = true)
    @NotBlank(message = "订单号必填")
    private String orderNo;
    @ApiModelProperty(value = "本次请求返回的唯一标识，此信息为本次人脸核身上传的信息。")
    private String h5faceId;
    @ApiModelProperty(value = "对 URL 参数 App ID、orderNo 和 SIGN ticket、code 的大写签名。")
    private String newSign;
}