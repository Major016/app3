package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QSystemLoginLog;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.date.DateUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:45
 * @Description:
 */
@Data
public class LoginLogRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("操作人用户名")
    private String operator;

    @ApiModelProperty("操作时间")
    private String operateTime;

    @ApiModelProperty("稽核类型")
    private String remark;

    @ApiModelProperty("IP地址")
    private String clientIp;

    @ApiModelProperty("当前页")
    private Integer page;

    @ApiModelProperty("页大小")
    private Integer size;

    @ApiModelProperty("案件号")
    private String caseNumber;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QSystemLoginLog qSystemLoginLog = QSystemLoginLog.systemLoginLog;
        // 稽核类型必填
        queryBuilder.and(qSystemLoginLog.remark.eq(remark));
        // 日期条件为空则默认最近6个月
        if (StringUtils.isBlank(operateTime)) {
            Date today = new Date();
            queryBuilder.and(qSystemLoginLog.operateTime.between(DateUtils.subtractDays(today, 180), today));
        }else {
            Date today = DateUtil.parse(operateTime);
            queryBuilder.and(qSystemLoginLog.operateTime.between(DateUtils.getTimeAtStartOfDay(today), DateUtils.getTimeAtEndOfDay(today)));
        }
        if (StringUtils.isNotBlank(operator)) {
            queryBuilder.and(qSystemLoginLog.operator.like(operator + "%"));
        }
        if (StringUtils.isNotBlank(clientIp)) {
            queryBuilder.and(qSystemLoginLog.clientIp.eq(clientIp));
        }
        if (StringUtils.isNotBlank(caseNumber)) {
            queryBuilder.and(qSystemLoginLog.caseNumber.eq(caseNumber));
        }
        return queryBuilder;
    }

}
