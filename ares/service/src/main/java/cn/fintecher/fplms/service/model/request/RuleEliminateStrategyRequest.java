package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.domain.QRuleEliminateStrategy;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: DateStrategyRequest
 * @Author: xixi.wang
 * @Date: 2020/11/20 14:28
 * @Version: 1.0
 */
@Data
public class RuleEliminateStrategyRequest {

    @ApiModelProperty(value = "策略代码")
    private String strategyNo;

    @ApiModelProperty("策略名称")
    private String strategyName;

    @ApiModelProperty("剔除渠道")
    private List<ChannelType> channelTypeList;

    @ApiModelProperty("策略优先级")
    private Integer strategyPriority;

    @ApiModelProperty("策略状态")
    @Enumerated(EnumType.STRING)
    private CommonState state;

    @ApiModelProperty("修改人")
    private String updateName;

    @ApiModelProperty("复核人")
    private String applyName;

    public BooleanBuilder getBuilder() {
        QRuleEliminateStrategy ruleEliminateStrategy = QRuleEliminateStrategy.ruleEliminateStrategy;
        BooleanBuilder builder = new BooleanBuilder();
        if (StringUtils.isNoneBlank(this.strategyNo)) {
            builder.and(ruleEliminateStrategy.strategyNo.eq(this.strategyNo));
        }
        if (Objects.nonNull(this.state)) {
            builder.and(ruleEliminateStrategy.state.eq(this.state));
        }
        if (Objects.nonNull(channelTypeList)){
            BooleanExpression booleanExpression = null;
            for(ChannelType channelType:channelTypeList){
                if(Objects.isNull(booleanExpression)){
                    booleanExpression = ruleEliminateStrategy.channelJson.contains(channelType.name());
                }else{
                    booleanExpression = booleanExpression.or(ruleEliminateStrategy.channelJson.contains(channelType.name()));
                }
            }
            builder.and(booleanExpression);
        }
        if (StringUtils.isNoneBlank(this.strategyName)) {
            builder.and(ruleEliminateStrategy.strategyName.like(this.strategyName + "%"));
        }
        if (StringUtils.isNoneBlank(this.updateName)) {
            builder.and(ruleEliminateStrategy.updateName.like(this.updateName + "%"));
        }
        if (StringUtils.isNoneBlank(this.applyName)) {
            builder.and(ruleEliminateStrategy.applyName.like(this.applyName + "%"));
        }
        return builder;
    }

}
