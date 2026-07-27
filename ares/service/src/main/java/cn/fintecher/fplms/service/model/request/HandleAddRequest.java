package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.SwitchState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 经办Request
 * @Date 2020/11/18 15:46
 **/
@Data
public class HandleAddRequest {

    @ApiModelProperty("Id")
    private Long id;

    @ApiModelProperty("规则码Id")
    private Long ruleId;

    @ApiModelProperty("经办")
    private Long userId;



}
