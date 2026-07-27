package cn.caijiajia.aresplus.dto.resp.face;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FaceRecognizeResultResp
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeResultResp implements Serializable {
    private static final long serialVersionUID = -6557278706844916347L;
    @ApiModelProperty(value = "是否比对成功:SUCCESS-成功,FAIL-失败")
    private String result;
    @ApiModelProperty(value = "比对Id")
    private Long id;
    @ApiModelProperty(value = "用户Id")
    private Long userId;
    @ApiModelProperty(value = "用户名")
    private String userName;
}