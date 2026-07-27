package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.domain.QDateStrategy;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Objects;

/**
 * @ClassName: DateStrategyRequest
 * @Author: xixi.wang
 * @Date: 2020/11/20 14:28
 * @Version: 1.0
 * @Description:
 */
@Data
public class DateStrategyRequest {

    @ApiModelProperty(value = "策略代码")
    private String strategyNo;

    @ApiModelProperty("策略名称")
    private String strategyName;

    @ApiModelProperty("策略状态")
    @Enumerated(EnumType.STRING)
    private CommonState state;

    @ApiModelProperty("修改人")
    private String updateName;

    @ApiModelProperty("复核人")
    private String applyName;

    public BooleanBuilder getBuilder() {
        QDateStrategy dateStrategy = QDateStrategy.dateStrategy;
        BooleanBuilder builder = new BooleanBuilder();
        if (StringUtils.isNoneBlank(this.strategyNo)) {
            builder.and(dateStrategy.strategyNo.eq(this.strategyNo));
        }
        if (Objects.nonNull(this.state)) {
            builder.and(dateStrategy.state.eq(this.state));
        }
        if (StringUtils.isNoneBlank(this.strategyName)) {
            builder.and(dateStrategy.strategyName.like(this.strategyName + "%"));
        }
        if (StringUtils.isNoneBlank(this.updateName)) {
            builder.and(dateStrategy.updateName.like(this.updateName + "%"));
        }
        if (StringUtils.isNoneBlank(this.applyName)) {
            builder.and(dateStrategy.applyName.like(this.applyName + "%"));
        }

        return builder;
    }

    }
