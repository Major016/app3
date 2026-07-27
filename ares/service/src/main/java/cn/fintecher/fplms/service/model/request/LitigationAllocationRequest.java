package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.DistributeMode;
import cn.fintecher.fplms.service.model.CollectorDistributionModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author: lei.huang
 * @Date: 2018/10/9 17:31
 * @Description:
 */
@Data
public class LitigationAllocationRequest {

    @ApiModelProperty(notes = "案件总金额")
    private BigDecimal caseAmtTotal = new BigDecimal(0);

    @ApiModelProperty(notes = "催收员总数")
    private Integer collectorTotal = new Integer(0);

    @ApiModelProperty(notes = "案件总数")
    private Integer caseNumTotal = new Integer(0);

    @ApiModelProperty(notes = "机构总数")
    private Integer deptTotal = new Integer(0);

    @ApiModelProperty(value = "催收分配")
    private List<CollectorDistributionModel> resDistModel;

    @ApiModelProperty(value = "分配策略 0-按金额平均，1-按数量平均，2-综合分配，3-按催收员配比")
    private DistributeMode distributeMode;

    @ApiModelProperty(value = "分案类型，诉讼分案LitigationDivision  委外诉讼分案DivisionLitigation")
    private String category = "LitigationDivision";
}
