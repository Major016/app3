package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TreatmentType;
import cn.fintecher.fplms.entity.domain.QCaseLegalRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 16:02 2021/2/27
 */
@Data
public class CaseLegalRecordListRequest {

    @ApiModelProperty(notes = "案件ID")
    private Long caseId;

    @ApiModelProperty(notes = "案件诉讼记录ID")
    private Long caseLegalRecordId;

    @ApiModelProperty(notes = "处理方式")
    private TreatmentType treatmentType;

    @ApiModelProperty("法院/仲裁委")
    private String court;

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseLegalRecord qCaseLegalRecord = QCaseLegalRecord.caseLegalRecord;
        if(Objects.nonNull(treatmentType)){
            booleanBuilder.and(qCaseLegalRecord.treatmentType.eq(treatmentType));
        }
        if(Objects.nonNull(court)){
            booleanBuilder.and(qCaseLegalRecord.court.eq(court.concat("%")));
        }
        return booleanBuilder;
    }
}
