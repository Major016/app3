package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QDayJobLog;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Data
public class DayBatchJobMonitorRequest extends BaseCommonSearchRequest {

    @ApiModelProperty(value = "开始时间前")
    private String beginDatePre;

    @ApiModelProperty(value = "开始时间后")
    private String beginDateAf;

    @ApiModelProperty(value = "结束时间前")
    private String endDatePre;

    @ApiModelProperty(value = "结束时间后")
    private String endDateAf;

    @ApiModelProperty(value = "任务处理状态0成功，1失败")
    private String runJobStatus;

    @ApiModelProperty(value = "处理环节")
    private String jobName;

    @ApiModelProperty("当前页")
    private Integer page;

    @ApiModelProperty("页大小")
    private Integer size;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QDayJobLog qDayJobLog = QDayJobLog.dayJobLog;
        //注意月份是MM
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (StringUtils.isNotBlank(beginDatePre) && StringUtils.isNotBlank(beginDateAf)) {
            try {
                Date date1 = simpleDateFormat.parse(beginDatePre);
                Date date2 = simpleDateFormat.parse(beginDateAf);
                booleanBuilder.and(qDayJobLog.beginTime.goe(date1));
                booleanBuilder.and(qDayJobLog.beginTime.loe(date2));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        if (StringUtils.isNotBlank(endDatePre) && StringUtils.isNotBlank(endDateAf)) {
            try {
                Date date1 = simpleDateFormat.parse(endDatePre);
                Date date2 = simpleDateFormat.parse(endDateAf);
                booleanBuilder.and(qDayJobLog.endTime.goe(date2));
                booleanBuilder.and(qDayJobLog.endTime.loe(date1));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        if (StringUtils.isNotBlank(runJobStatus)) {
            booleanBuilder.and(qDayJobLog.runJobStatus.eq(this.runJobStatus));
        }
        if (StringUtils.isNotBlank(jobName)) {
            booleanBuilder.and(qDayJobLog.jobName.eq(this.jobName));
        }
        return booleanBuilder;
    }
}
