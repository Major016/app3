package cn.caijiajia.aresjob.req;

import cn.caijiajia.aresjob.model.UserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * The type Case allot req.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseAllotReq {

    /**
     * 规则码
     */
    @ApiModelProperty("规则码")
    public String ruleCode;

    /**
     * 主催、协催
     */
    @ApiModelProperty("主催、协催")
    @NotNull
    public String turnProperty;

    /**
     * 待分配客户
     */
    @ApiModelProperty("待分配客户")
    @NotNull
    public List<String> caseNumbers;

    /**
     * 经办
     */
    @ApiModelProperty("经办")
    @NotNull
    public List<Long> userIds;

    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    @NotNull
    public UserModel userModel;

    /**
     * 协催天数
     */
    @ApiModelProperty("协催天数")
    public Integer assistDays;

    /**
     * 协催金额维度
     */
    @ApiModelProperty("协催金额维度")
    public String amountType;

    /**
     * 协催填充方式
     */
    @ApiModelProperty("协催填充方式")
    public String distributionMode;

    /**
     * 催收方式
     */
    @ApiModelProperty("催收方式")
    public String ruleCategory;


}
