package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 9:58
 */
@Data
public class EntityIdStrategyLogRequest {

    @ApiModelProperty("策略id")
    private Long id;

}
