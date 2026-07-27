package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 发起策略扣款请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "DeductStrategyRequest", description = "发起策略扣款请求")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeductStrategyRequest implements Serializable {
    private static final long serialVersionUID = -2019996430740059276L;
    @ApiModelProperty(value = "客户号", required = true)
    @NotBlank
    private String caseNumber;
    @ApiModelProperty(value = "扣款类型", required = true)
    @NotNull
    private Integer deductType;
}