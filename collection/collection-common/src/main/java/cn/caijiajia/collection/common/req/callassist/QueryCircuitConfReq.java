package cn.caijiajia.collection.common.req.callassist;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 查询线路配置
 * @author qiumingli3368
 * @date 2024/7/3 16:03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QueryCircuitConfReq")
public class QueryCircuitConfReq {
    /**
     * 线路前缀
     */
    @ApiModelProperty(value = "线路前缀")
    private String phoneCircuitPrefix;

    /**
     * 线路ip
     */
    @ApiModelProperty(value = "线路ip")
    private String phoneCircuitIp;

    /**
     * 供应商
     */
    @ApiModelProperty(value = "供应商")
    private String supplier;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态")
    private String status;

    /**
     * 业务线
     */
    @ApiModelProperty(value = "业务线",required = true)
    @NotNull(message = "业务线code不能为空")
    private List<String> bizCodes;
}
