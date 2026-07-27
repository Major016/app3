package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 电催个人案件池的查询Request
 * @Date 2018/9/25
 */
@Data
public class TelPersonalCasePoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {
    @ApiModelProperty("个人案件池选择的第几条")
    private int page;
    @ApiModelProperty("当前页")
    private int index;
    @ApiModelProperty("一页显示几条")
    private int size;
    @ApiModelProperty("案件池：1个人 2团队")
    private int type;
    @ApiModelProperty("当前客户号")
    private String currentCaseNumber;

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("手机虚拟号")
    private String fakeMobile;

    @ApiModelProperty("主叫号码")
    private String fromRouteNo;

    @ApiModelProperty("属性：NORMAL-普通 HELP-协催")
    private String attribute;

    private RuleCategory ruleCategory;

    private String source;

    @ApiModelProperty(value = "催收达成 N-未完成 Y-已完成")
    private String collectionAchieve;

    public int getPageNumber(){
        return this.page*this.size+index;
    }

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        //催收方式为电催
        if (Objects.nonNull(this.ruleCategory)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.eq(ruleCategory));
        } else {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI));
        }
        //催收状态为入催
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.collectionStatus.eq("入催"));
        //停催状态为否
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.stopCollectionStatus.eq("NO"));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.TEL));
        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.uid.eq(this.uid));
        }
        if(StringUtils.isNotBlank(source)){
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.source.eq(this.source));
        }
        return queryBuilder;
    }

    public BooleanBuilder generateCaseSearchForUrgingBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        //催收方式为电催
        if (Objects.nonNull(this.ruleCategory)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.eq(ruleCategory));
        } else {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI));
        }
        //催收状态为入催
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.collectionStatus.eq("入催"));

        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.uid.eq(this.uid));
        }
        if(StringUtils.isNotBlank(source)){
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.source.eq(this.source));
        }
        return queryBuilder;
    }
}
