package cn.caijiajia.themis.dto.req.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 批次材料密码获取请求
 *
 * @author shijianpeng
 */
@ApiModel("批次材料密码获取请求")
@Data
public class SftpPushRecordPasswordReq implements Serializable {
    private static final long serialVersionUID = -6451177906672937505L;
    @ApiModelProperty("id")
    @NotNull(message = "id必传")
    private Long id;
}
