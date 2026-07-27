package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 批次回收请求
 *
 * @author shijianpeng
 */
@Data
@ApiModel(description = "批次回收请求")
public class LawBatchRecycleReq implements Serializable {
    private static final long serialVersionUID = -5141229264406023777L;
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不为空")
    private String batchNo;
}
