package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 列表未匹配上的规则码+名称信息
 *
 * @author shijianpeng
 */
@Data
public class RuleCodeNotMatchResponse implements Serializable {
    private static final long serialVersionUID = -8147648851476186613L;
    @ApiModelProperty("未查询到的规则码")
    private List<String> ruleCodes;
    @ApiModelProperty("未查询到的规则码名称")
    private List<String> ruleNames;
}
