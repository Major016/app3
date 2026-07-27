package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.Handle;
import cn.fintecher.fplms.entity.domain.QManualDayJobLog;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.managentment.QUser;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**  手动分案 参数
 * @Author: chenyuhu
 * @Date: 2021/7/20 16:45
 * @Description:
 */
@Data
public class ManualDayBatchJobRequest  extends BaseCommonSearchRequest {

    @ApiModelProperty(notes = "操作时间开始")
    private String operatorRealTimePre;

    @ApiModelProperty(notes = "操作时间结束")
    private String operatorRealTimeAf;

    @ApiModelProperty(notes = "操作类型")
    private String operatorType;

    @ApiModelProperty(notes = "任务处理状态")
    private String jobStatus;

    @ApiModelProperty("当前页")
    private Integer page;

    @ApiModelProperty("页大小")
    private Integer size;
    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QManualDayJobLog qManualDayJobLog = QManualDayJobLog.manualDayJobLog;
        //注意月份是MM
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(Constants.DATE_TIME_PATTERN);
        if (StringUtils.isNotEmpty(operatorRealTimePre)&&StringUtils.isNotEmpty(operatorRealTimeAf)) {
            try {
                booleanBuilder.and(qManualDayJobLog.operatorTime.between(simpleDateFormat.parse(operatorRealTimePre),simpleDateFormat.parse(operatorRealTimeAf)));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        if (StringUtils.isNotBlank(this.operatorType)) {
            OperatorType enumFromString = getEnumFromString(OperatorType.class, operatorType);
            booleanBuilder.and(qManualDayJobLog.operatorType.eq(enumFromString));
        }
        if (StringUtils.isNotBlank(this.jobStatus)) {
            TaskStatus enumFromString = getEnumFromString(TaskStatus.class, jobStatus);
            booleanBuilder.and(qManualDayJobLog.jobStatus.eq(enumFromString));
        }
        return booleanBuilder;
    }

    /**
     * A common method for all enums since they can't have another base class
     * @param <T> Enum type
     * @param c enum type. All enums must be all caps.
     * @param string case insensitive
     * @return corresponding enum, or null
     */
    public  <T extends Enum<T>> T getEnumFromString(Class<T> c, String string) {
        if( c != null && string != null ) {
            try {
                return Enum.valueOf(c, string.trim().toUpperCase());
            } catch(IllegalArgumentException ex) {
            }
        }
        return null;
    }
}
