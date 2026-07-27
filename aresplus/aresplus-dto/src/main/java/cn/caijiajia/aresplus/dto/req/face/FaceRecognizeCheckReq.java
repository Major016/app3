package cn.caijiajia.aresplus.dto.req.face;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * FaceRecognizeCheckReq
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeCheckReq implements Serializable {
    private static final long serialVersionUID = 847650808556278136L;
    @ApiModelProperty(value = "用户名", required = true)
    @NotBlank(message = "用户名必填")
    private String userName;
}