package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.entity.domain.QCaseTurnRecord;
import cn.fintecher.fplms.entity.domain.QCaseTurnRecordHistory;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.date.DateUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Data
public class CaseTurnHistoryRequest {

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty("案件属性")
    @Enumerated(EnumType.STRING)
    private TurnProperty turnProperty;

    @ApiModelProperty("操作开始时间")
    private Date createdAtMin;
    @ApiModelProperty("操作结束时间")
    private Date createdAtMax;


    public Map<String,Object>  generateQueryBuilder(){
        Map<String,Object> map=new HashMap<>();
        //默认查主表近100天数据
        map.put("table","plcCaseTurnRecord");
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        //指定查询三个月之前的数据走历史表,但委外的最长时间是三个月，故取100天
        if(Objects.nonNull(createdAtMin) && createdAtMin.before(DateUtils.addDays(DateUtils.currentDay(),-100))){
            QCaseTurnRecordHistory qCaseTurnRecordHistory = QCaseTurnRecordHistory.caseTurnRecordHistory;
            booleanBuilder.and(qCaseTurnRecordHistory.createdAt.after(createdAtMin)).and(qCaseTurnRecordHistory.createdAt.before(DateUtils.addDays(DateUtils.currentDay(),-100)));
            if(StringUtils.isNotBlank(caseNumber)){
                booleanBuilder.and(qCaseTurnRecordHistory.caseNumber.eq(caseNumber));
            }
            if(Objects.nonNull(turnProperty)){
                booleanBuilder.and(qCaseTurnRecordHistory.turnProperty.eq(turnProperty));
            }
            map.put("table","plcCaseTurnRecordHistory");
            map.put("build",booleanBuilder);
            return map;
        }
        //否则走主表
        QCaseTurnRecord qCaseTurnRecord = QCaseTurnRecord.caseTurnRecord;
        if(StringUtils.isNotBlank(caseNumber)){
            booleanBuilder.and(qCaseTurnRecord.caseNumber.eq(caseNumber));
        }
        if(Objects.nonNull(turnProperty)){
            booleanBuilder.and(qCaseTurnRecord.turnProperty.eq(turnProperty));
        }
        if(Objects.isNull(createdAtMin)){
            booleanBuilder.and(qCaseTurnRecord.createdAt.after(DateUtils.addDays(DateUtils.currentDay(),-100)));
        }
        if(Objects.nonNull(createdAtMin) && createdAtMin.after(DateUtils.addDays(DateUtils.currentDay(),-100))){
            booleanBuilder.and(qCaseTurnRecord.createdAt.after(createdAtMin));
        }
        if(Objects.nonNull(createdAtMax)){
            booleanBuilder.and(qCaseTurnRecord.createdAt.before(createdAtMax));
        }
        map.put("build",booleanBuilder);
        return map;
    }

}