package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 获取策略扣款剩余次数
 *
 * @author shijianpeng
 */
@ApiModel(value = "DeductLeftCountResponse", description = "获取策略扣款剩余次数响应")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeductLeftCountResponse implements Serializable {
    private static final long serialVersionUID = 994843288334626935L;
    @ApiModelProperty(value = "剩余次数", required = true)
    private Integer leftCount;
}
