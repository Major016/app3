package cn.caijiajia.aresplus.dto.vo.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询号码明文响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "查询号码明文响应")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderSensitiveDetailVO implements Serializable {
    private static final long serialVersionUID = -5317194855003401108L;
    @ApiModelProperty(value = "手机号码")
    private String mobile;
}

