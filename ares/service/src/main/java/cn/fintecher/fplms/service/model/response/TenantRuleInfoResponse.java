package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.vo.ResourceAuthVo;
import cn.fintecher.fplms.common.vo.TenantVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Author: liuyafei
 * @Description:
 */
@Data
public class TenantRuleInfoResponse {

    @ApiModelProperty(value = "租户列表")
    List<TenantVo> tenants;
}
