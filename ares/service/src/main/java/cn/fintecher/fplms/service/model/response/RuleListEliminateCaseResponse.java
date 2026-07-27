package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.StrategyEliminateType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;
@Data
public class RuleListEliminateCaseResponse {
    @ApiModelProperty(notes = "剔除有效时间")
    private Date date;
    @ApiModelProperty(notes = "剔除类型")
    @Enumerated(EnumType.STRING)
    private StrategyEliminateType strategyEliminateType;
}
