package cn.caijiajia.aresplus.dto.req.rule;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 协催规则码列表更新请求
 *
 * @author shijianpeng
 */
@ApiModel("协催规则码列表更新请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class AssistRuleCodeUpdateReq extends AssistRuleCodeAddReq {
    private static final long serialVersionUID = 8181290195457353103L;
    @ApiModelProperty("id")
    @NotNull
    private Long id;

    @ApiModelProperty("当前登录用户")
    private BaseUserModel userModel;
}
