package cn.caijiajia.aresplus.dto.resp.face;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FaceRecognizeUrlGetResp
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeUrlGetResp implements Serializable {
    private static final long serialVersionUID = 8156233147637566904L;
    @ApiModelProperty(value = "人脸识别Url")
    private String url;
}