package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.QRuleCode;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.Size;
import java.util.List;
import java.util.Objects;

/**
 * @Description 队列查询Request
 * @Date 2020/11/18 16:11
 **/
@Data
public class CaseQueueSearchRequest {

    @ApiModelProperty("规则代码")
    private String ruleCode;
    @Size(max = 500, message = "ruleCodes超过上限")
    @ApiModelProperty("规则代码批量")
    private List<String> ruleCodes;
    @ApiModelProperty("规则名词")
    private String ruleName;
    @Size(max = 500, message = "ruleNames超过上限")
    @ApiModelProperty("规则名词批量")
    private List<String> ruleNames;
    @ApiModelProperty(notes = "催收方式")
    private RuleCategory ruleCategory;

    @ApiModelProperty(notes = "规则码状态")
    private CommonState status;

    @ApiModelProperty(notes = "催收方式")
    private List<RuleCategory> ruleCategoryList;

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QRuleCode rule =  QRuleCode.ruleCode1;
        if(StringUtils.isNotBlank(ruleCode)){
            booleanBuilder.and(rule.ruleCode.like(ruleCode.trim().concat("%")));
        } else if (CollectionUtils.isNotEmpty(ruleCodes)) {
            booleanBuilder.and(rule.ruleCode.in(ruleCodes));
        }
        if (StringUtils.isNotBlank(ruleName)) {
            booleanBuilder.and(rule.ruleName.like(ruleName.trim().concat("%")));
        } else if (CollectionUtils.isNotEmpty(ruleNames)) {
            booleanBuilder.and(rule.ruleName.in(ruleNames));
        }
        if(Objects.nonNull(status)){
            booleanBuilder.and(rule.status.eq(status));
        }
        if(Objects.nonNull(ruleCategory)){
            booleanBuilder.and(rule.ruleCategory.eq(ruleCategory));
        }
        if(CollectionUtils.isNotEmpty(ruleCategoryList)){
            booleanBuilder.and(rule.ruleCategory.in(ruleCategoryList));
        }
        return booleanBuilder;
    }
}
