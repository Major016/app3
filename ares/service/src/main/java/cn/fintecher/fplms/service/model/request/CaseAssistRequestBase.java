package cn.fintecher.fplms.service.model.request;


import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author
 */
@Data
public class CaseAssistRequestBase extends BaseCommonCaseAssistRequest {

    @ApiModelProperty("是否为团队案件查询：true代表团队案件池，false代表个人案件池")
    private Boolean flag;

    public BooleanBuilder generateQuery() {
        return generateQueryBuilder();
    }

}

