package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 9:58
 */
@Data
public class EntityIdStrategyStateUpdateRequest {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("实体ID策略状态")
    private CommonState entityStrategyState;

}
