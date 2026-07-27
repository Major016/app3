package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 对照表
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ComparisonInfoReq extends PageRequest {
    private static final long serialVersionUID = 3902283649040250655L;
    @ApiModelProperty("对照表名称")
    private String comparisonName;

    @ApiModelProperty("业务线")
    private String tenantCode;
}
