package cn.caijiajia.aresplus.dto.resp.caseinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 个人案件池
 */
@Data
public class TelPersonalCasePoolResponse extends CaseInfoResponse {
    @ApiModelProperty(value = "分案时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date distributeTime;

    @ApiModelProperty("排序")
    private int index;

    @ApiModelProperty("当天还款金额")
    private BigDecimal todayMoney;

    @ApiModelProperty("电话号码(最近一次电话码)")
    private String dnis;

    @ApiModelProperty(value = "最近电话码时间(最近电话时间)")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("最近登录时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date latelyLoginTime;
}
