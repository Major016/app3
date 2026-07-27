package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 电催案件管理的团队案件池Response
 * @Date 2018/9/26
 */
@Data
public class TelTeamCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "分案时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date distributeTime;
    @ApiModelProperty("当天还款金额")
    private BigDecimal todayMoney;
    @ApiModelProperty("留存到期日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date caseExpireDate;
    @ApiModelProperty("经办")
    private String currentCollectorRealName;
    @ApiModelProperty("协催经办")
    private String assistCollectorRealName;
    @ApiModelProperty("协催到期日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date assistCaseExpireDate;

    @ApiModelProperty("电话号码(最近一次电话码)")
    private String dnis;

    @ApiModelProperty(value = "最近电话码时间(最近电话时间)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("最近登录时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date latelyLoginTime;
}
