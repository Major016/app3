package cn.caijiajia.aresplus.dto.req.rule;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 协催规则码列表详情请求
 *
 * @author shijianpeng
 */
@ApiModel("协催规则码列表详情请求")
@Data
public class AssistRuleCodeGetReq implements Serializable {
    private static final long serialVersionUID = 8181290195457353103L;
    @ApiModelProperty("id")
    @NotNull
    private Long id;
}
