package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 电催案件结清案件查询Response
 * @Date 2018/9/27
 */
@Data
public class TelSettleCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty("当天还款金额")
    private BigDecimal todayMoney;

    @ApiModelProperty(value = "分案时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date distributeTime;

    @ApiModelProperty("电话号码(最近一次电话码)")
    private String dnis;

    @ApiModelProperty(value = "最近电话码时间(最近电话时间)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

}
