package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.CommonFlag;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 个人案件池返回Response
 * @Date 2018/9/26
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
