package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CaseMark;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 *  @author
 */
@Data
public class CaseMarkParams {

    @ApiModelProperty("案件ID集合")
    private List<Long> caseIds;

    @ApiModelProperty("协催案件Id")
    private List<Long> caseAssistIds;

    @ApiModelProperty("打标标记")
    private CaseMark caseMark;
}
