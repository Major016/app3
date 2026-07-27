package cn.caijiajia.aresplus.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 失联修复动作响应。
 *
 * <p>动作侧当前只需要回传批次号，供经营计划日志和后续查询任务关联。</p>
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "失联修复动作响应")
public class LostContactRepairActionResponse implements Serializable {
    private static final long serialVersionUID = 222138485781894217L;

    /**
     * 本次动作报送生成的批次号。
     */
    @ApiModelProperty(value = "批次号")
    private String batchNo;
}
