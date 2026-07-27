package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecordRepair;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

@Data
public class CaseFollowupRecordRepairRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("电话拨打人")
    private String callName;

    @ApiModelProperty("处理状态")
    private Long status;

    @ApiModelProperty("结束时间Min")
    private Date endTimeMin;

    @ApiModelProperty("结束时间Max")
    private Date endTimeMax;

    @ApiModelProperty("callId")
    private String callId;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseFollowupRecordRepair qCaseFollowupRecordRepair = QCaseFollowupRecordRepair.caseFollowupRecordRepair;

        queryBuilder.and(qCaseFollowupRecordRepair.status.eq(0));//未处理

        if(ObjectUtil.isNotEmpty(caseNumber)){
            queryBuilder.and(qCaseFollowupRecordRepair.caseNumber.eq(this.caseNumber));
        }

        if(ObjectUtil.isNotEmpty(callName)){//需要在前面对该req 的该字段进行赋值
            queryBuilder.and(qCaseFollowupRecordRepair.callName.eq(this.callName));
        }

        if(ObjectUtil.isNotEmpty(endTimeMin)){//需要在前面对该req 的该字段进行赋值
            queryBuilder.and(qCaseFollowupRecordRepair.endTime.goe(endTimeMin));
        }

        if(ObjectUtil.isNotEmpty(endTimeMax)){//需要在前面对该req 的该字段进行赋值
            queryBuilder.and(qCaseFollowupRecordRepair.endTime.loe(endTimeMax));
        }

        if(ObjectUtil.isNotEmpty(callId)){
            queryBuilder.and(qCaseFollowupRecordRepair.callId.eq(this.callId));
        }

        return queryBuilder;
    }
}
