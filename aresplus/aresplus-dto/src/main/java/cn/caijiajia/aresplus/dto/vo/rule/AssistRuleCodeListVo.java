package cn.caijiajia.aresplus.dto.vo.rule;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 协催规则码
 *
 * @author shijianpeng
 */
@ApiModel("协催规则码")
@Data
public class AssistRuleCodeListVo implements Serializable {
    private static final long serialVersionUID = 2968144292473022029L;
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("规则码编码")
    private String ruleCode;
    @ApiModelProperty("规则名称")
    private String ruleName;
    @ApiModelProperty("规则码状态：ENABLED-启用,DISABLED-停用")
    private String status;
    @ApiModelProperty("规则码状态描述：ENABLED-启用,DISABLED-停用")
    private String statusDesc;
    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    @ApiModelProperty("更新人")
    private String updatedBy;
}
