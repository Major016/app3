package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EntityStrategyState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QEntityIdStrategyConfig;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 9:58
 */
@Data
public class EntityIdStrategyConfigSearchRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("策略名称")
    private String strategyName;

    @ApiModelProperty("策略状态")
    private CommonState commonState;

    @Override
    public BooleanBuilder generateQueryBuilder() {

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QEntityIdStrategyConfig qEntityIdStrategyConfig = QEntityIdStrategyConfig.entityIdStrategyConfig;
        if (Objects.nonNull(strategyName)) {
            booleanBuilder.and(qEntityIdStrategyConfig.strategyName.startsWith(strategyName));
        }
        if (Objects.nonNull(commonState)) {
            booleanBuilder.and(qEntityIdStrategyConfig.commonState.eq(commonState));
        }
        return booleanBuilder;

    }
}
