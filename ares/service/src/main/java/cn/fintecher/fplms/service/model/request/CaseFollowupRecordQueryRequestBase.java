package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecordHistory;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.*;

/**
 * @Author: jian.li
 * @Description: 查询跟进记录的Request
 * @Date 2018/9/29
 */
@Data
public class CaseFollowupRecordQueryRequestBase extends BaseCommonSearchRequest {

    public static final int INT = 37;

    @ApiModelProperty("客户号")
    @NotNull(message = "{caseNumber.is.required}")
    private String caseNumber;

    @ApiModelProperty("社会关系")
    private String relationShip;

    @ApiModelProperty("联系人id")
    private Long contId;
    @ApiModelProperty("电话号码")
    private String targetPhone;

    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMax;

    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMin;

    @ApiModelProperty("呼叫类型")
    private Integer callType;

    @ApiModelProperty("联系人姓名")
    private String contName;

    @ApiModelProperty("电话码")
    private String phoneCode;

    @ApiModelProperty("操作人")
    private String operatorRealName;

    @ApiModelProperty("是否联系到人")
    private String isCanContactPerson;

    @ApiModelProperty("操作时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operatorAtMax;

    @ApiModelProperty("操作时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operatorAtMin;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseFollowupRecord qCaseFollowupRecord = QCaseFollowupRecord.caseFollowupRecord;
        if(Objects.nonNull(this.relationShip)){
            booleanBuilder.and(qCaseFollowupRecord.relationShip.like(this.relationShip + "%"));
        }
        if(Objects.nonNull(this.targetPhone)){
            booleanBuilder.and(qCaseFollowupRecord.targetPhone.eq(this.targetPhone));
        }
        if(Objects.nonNull(this.caseNumber)){
            booleanBuilder.and(qCaseFollowupRecord.caseNumber.eq(this.caseNumber));
        }

        if (Objects.nonNull(this.createdAtMax)) {
            booleanBuilder.and(qCaseFollowupRecord.createdAt.loe(this.createdAtMax));
        }
        if (Objects.nonNull(this.createdAtMin)) {
            booleanBuilder.and(qCaseFollowupRecord.createdAt.goe(this.createdAtMin));
        }
        if (Objects.nonNull(this.callType)) {
            booleanBuilder.and(qCaseFollowupRecord.callType.eq(this.callType));
        }
        if (Objects.nonNull(this.contName)) {
            booleanBuilder.and(qCaseFollowupRecord.contName.eq(this.contName));
        }
        if (Objects.nonNull(this.operatorRealName)) {
            booleanBuilder.and(qCaseFollowupRecord.operatorRealName.eq(this.operatorRealName));
        }

        if (Objects.nonNull(this.operatorAtMax)) {
            booleanBuilder.and(qCaseFollowupRecord.operatorTime.loe(this.operatorAtMax));
        }
        if (Objects.nonNull(this.operatorAtMin)) {
            booleanBuilder.and(qCaseFollowupRecord.operatorTime.goe(this.operatorAtMin));
        }

        return booleanBuilder;
    }

}
