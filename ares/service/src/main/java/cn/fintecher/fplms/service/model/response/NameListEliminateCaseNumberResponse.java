package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ChannelType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 10:11
 */
@Data
public class NameListEliminateCaseNumberResponse {

    @ApiModelProperty(notes = "名单剔除策略ID")
    private Long strategyId;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty(notes = "剔除渠道")
    private ChannelType channelType;

    @ApiModelProperty("有效日期")
    private Date effectiveTime;

    @ApiModelProperty("剔除原因")
    private String remark;

    @ApiModelProperty("剔除类型")
    private String strategyEliminateType;
}
