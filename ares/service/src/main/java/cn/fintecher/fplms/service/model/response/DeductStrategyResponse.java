package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 发起策略扣款响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "DeductStrategyResponse", description = "发起策略扣款响应")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeductStrategyResponse implements Serializable {
    private static final long serialVersionUID = 1576710367337873475L;
    @ApiModelProperty(value = "错误提示")
    private String errorMsg;
}
