package cn.caijiajia.aresplus.dto.req.face;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * FaceRecognizeRecordPhotoReq
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeRecordPhotoReq implements Serializable {
    private static final long serialVersionUID = -5482163966590413398L;
    @ApiModelProperty(value = "比对Id")
    @NotNull(message = "比对Id必填写")
    private Long id;
    @ApiModelProperty(value = "照片类型:COMPARISON-比对源照片,RETURN-返回的活体照片")
    @NotEmpty(message = "照片类型必填写")
    private Set<String> photoTypes;
    @ApiModelProperty(value = "Ip", hidden = true)
    @NotBlank(message = "Ip必填写")
    private String ip;
    @ApiModelProperty(value = "用户名", hidden = true)
    @NotBlank(message = "用户名必填写")
    private String userName;
}
