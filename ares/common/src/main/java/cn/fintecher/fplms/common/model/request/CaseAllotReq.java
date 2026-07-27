package cn.fintecher.fplms.common.model.request;

import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseAllotReq {

    @ApiModelProperty("规则码")
    public String ruleCode;

    @ApiModelProperty("主催、协催")
    @NotNull
    public String turnProperty;

    @ApiModelProperty("待分配客户")
    @NotNull
    public List<String> caseNumbers;

    @ApiModelProperty("经办")
    @NotNull
    public List<Long> userIds;

    @ApiModelProperty("经办")
    @NotNull
    public UserModel userModel;

    @ApiModelProperty("协催天数")
    public Integer assistDays;

    @ApiModelProperty("协催金额维度")
    public String amountType;

    @ApiModelProperty("协催填充方式")
    public String distributionMode;

    @ApiModelProperty("催收方式")
    public String ruleCategory;

}
