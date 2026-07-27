package cn.caijiajia.aresplus.dto.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * OfflineRepayApplyResultResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayApplyResultResp {
    @ApiModelProperty(value = "预约单号")
    private List<String> reserveNos;
}
