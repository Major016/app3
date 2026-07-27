package cn.caijiajia.aresplus.dto.req.rule;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 协催规则码列表查询请求
 *
 * @author shijianpeng
 */
@ApiModel("协催规则码列表查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class AssistRuleCodeListReq extends PageRequest {
    private static final long serialVersionUID = 8181290195457353103L;
    @ApiModelProperty("规则码编码")
    private String ruleCode;
    @ApiModelProperty("规则名称")
    private String ruleName;
    @ApiModelProperty("规则码状态：ENABLED-启用,DISABLED-停用")
    private String status;
    @ApiModelProperty(value = "默认租户编号")
    private String selectTenantCode;
}
