package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.StrategyEliminateType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 10:11
 */
@Data
public class NameListEliminateCaseResponse {
    @ApiModelProperty(notes = "账户")
    private String caseNumber;
    @ApiModelProperty(notes = "剔除渠道")
    private ChannelType channelType;
    @ApiModelProperty(notes = "剔除有效时间")
    private Date date;
    @ApiModelProperty(notes = "剔除类型")
    @Enumerated(EnumType.STRING)
    private StrategyEliminateType strategyEliminateType;

}
