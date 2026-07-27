package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/5/11 11:31
 */
@Data
public class QueryAllDeviceReq {

    @ApiModelProperty("工作手机供应商")
    private String mobileSupplier;
}
