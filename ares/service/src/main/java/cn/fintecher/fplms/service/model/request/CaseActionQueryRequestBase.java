package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseAction;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 查询跟进记录的Request
 * @Date 2018/9/29
 */
@Data
public class CaseActionQueryRequestBase extends BaseCommonSearchRequest {

    public static final int INT = 37;

    @ApiModelProperty("客户号")
    @NotNull(message = "{caseNumber.is.required}")
    private String caseNumber;
    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMax;

    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMin;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseAction qCaseAction = QCaseAction.caseAction;
        if(Objects.nonNull(this.caseNumber)){
            booleanBuilder.and(qCaseAction.caseNumber.eq(this.caseNumber));
        }
        if (Objects.nonNull(this.createdAtMax)) {
            booleanBuilder.and(qCaseAction.createdAt.loe(this.createdAtMax));
        }
        if (Objects.nonNull(this.createdAtMin)) {
            booleanBuilder.and(qCaseAction.createdAt.goe(this.createdAtMin));
        }
        return booleanBuilder;
    }
}
