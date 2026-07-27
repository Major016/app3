package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 批次打标请求
 *
 * @author shijianpeng
 */
@Data
@ApiModel(description = "批次打标请求")
public class LawTagBatchReq implements Serializable {
    private static final long serialVersionUID = 4099287499069124057L;
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不为空")
    private String batchNo;
    @ApiModelProperty("打标类型")
    @NotBlank(message = "打标类型不为空")
    private String tagType;
}
