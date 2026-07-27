package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EntityType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 9:58
 */
@Data
public class EntityIdStrategyConfigRequest {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("策略名称")
    private String strategyName;

    @ApiModelProperty("优先级")
    private String priorityNo;

    @ApiModelProperty("实体类型:A,C,X")
    private EntityType entityType;

    @ApiModelProperty("实体编码")
    private String entityCode;

    @ApiModelProperty("实体编码含义")
    private String entityCodeMeaning;

    @ApiModelProperty("策略注记")
    private String strategyNotes;

    @ApiModelProperty("公式JSON")
    private String formulaJson;

    @ApiModelProperty("策略状态")
    private CommonState commonState;

}
