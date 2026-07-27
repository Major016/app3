package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;


/**  切换租户
 * @Author: 刘亚飞
 * @Description:
 */
@Data
public class TenantSelectRequest {


    @ApiModelProperty("租户编号")
    @NotNull
    private String tenantCode;


}
