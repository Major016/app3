package cn.caijiajia.aresplus.dto.vo.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * ReductionNotaryResultVO
 *
 * @author shijianpeng
 */
@Data
public class ReductionNotaryResultVO implements Serializable {
    private static final long serialVersionUID = 6339618040740017874L;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "workOrderNo")
    private String workOrderNo;
    @ApiModelProperty(value = "签署状态:SUCCESS/FAIL")
    private String signStatus;
    @ApiModelProperty(value = "订单")
    private List<ReductionNotaryOrderResultVO> orderInfos;
}
