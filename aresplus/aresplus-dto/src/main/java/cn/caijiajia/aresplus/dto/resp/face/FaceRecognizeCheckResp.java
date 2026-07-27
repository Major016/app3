package cn.caijiajia.aresplus.dto.resp.face;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FaceRecognizeCheckResp
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeCheckResp implements Serializable {
    private static final long serialVersionUID = 3416245062970943620L;
    @ApiModelProperty(value = "姓名")
    private String realName;
    @ApiModelProperty(value = "是否协议签署过：YES-是,NO-否")
    private String contractSign;
    @ApiModelProperty(value = "是否存在有效期内的人脸照片：YES-是,NO-否")
    private String hasEffectiveFacePhoto;
}