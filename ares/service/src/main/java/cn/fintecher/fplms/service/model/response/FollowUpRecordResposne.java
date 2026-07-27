package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.AddressStatus;
import cn.fintecher.fplms.common.enums.AddressType;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.FollowupType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Date;

/**
 *  @author
 */
@Data
public class FollowUpRecordResposne {

    @ApiModelProperty("案件id")
    private Long caseId;

    @ApiModelProperty(value = "逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "行动类型")
    @Enumerated(EnumType.STRING)
    private FollowupType followupType;

    @ApiModelProperty("行动代码")
    @Enumerated(EnumType.STRING)
    private FollowupBack followupBack;

    @ApiModelProperty("行动时间")
    private Date followTime;

    @ApiModelProperty("行动金额")
    private BigDecimal followAmount;

    @ApiModelProperty("复核时间")
    private Date checkTime;

    @ApiModelProperty("行动说明")
    private String followContent;

    @ApiModelProperty("催收对象")
    private String relationship;

    @ApiModelProperty("催收姓名")
    private String targetName;

    @ApiModelProperty("地址类型")
    @Enumerated(value = EnumType.STRING)
    private AddressType addressType;

    @ApiModelProperty("外访地址Id")
    private Long areaId;

    @ApiModelProperty("详细地址")
    private String addressDetail;

    @ApiModelProperty("地址状态")
    @Enumerated(EnumType.STRING)
    private AddressStatus addressStatus;

    @ApiModelProperty("还款金额")
    private BigDecimal repayAmount;

    @ApiModelProperty("还款日期")
    private Date repayDate;

}
