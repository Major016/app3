package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;


@Data
public class FollowupRecordRequest extends BaseCommonSearchRequest {
    @NotNull
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMax;

    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMin;

    @ApiModelProperty("电话号码")
    private String targetPhone;


    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseFollowupRecord qCaseFollowupRecord = QCaseFollowupRecord.caseFollowupRecord;
        if(Objects.nonNull(this.targetPhone)){
            booleanBuilder.and(qCaseFollowupRecord.targetPhone.eq(this.targetPhone));
        }
        if (Objects.nonNull(this.createdAtMax)) {
            booleanBuilder.and(qCaseFollowupRecord.createdAt.loe(this.createdAtMax));
        }
        if (Objects.nonNull(this.createdAtMin)) {
            booleanBuilder.and(qCaseFollowupRecord.createdAt.goe(this.createdAtMin));
        }else {
            Date date = DateUtils.addYears(new Date(), -1);
            booleanBuilder.and(qCaseFollowupRecord.createdAt.goe(date));
        }
        return booleanBuilder;
    }
}
